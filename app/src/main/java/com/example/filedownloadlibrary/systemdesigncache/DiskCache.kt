package com.example.filedownloadlibrary.systemdesigncache

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Persistent disk cache backed by the app's cache directory.
 *
 * Architecture (per article):
 *  - Each cached item is written as a binary file in [cacheDir]; the file name is a UUID
 *    (item keys may contain characters illegal in file paths).
 *  - A JSON "journal" file tracks metadata: key → { uuid, size_bytes, access_count,
 *    last_accessed, state }.
 *  - Items are marked DIRTY while being written and CLEAN once complete, so orphaned
 *    DIRTY entries can be pruned on initialisation (e.g. after an app crash).
 *  - Eviction is applied before each write according to the configured policy.
 */
class DiskCache(
    context: Context,
    private val maxSizeBytes: Long,
    private val evictionPolicy: EvictionPolicy = EvictionPolicy.LRU
) : Cache<String, ByteArray> {

    // ── Journal entry state ──────────────────────────────────────────────────────

    private enum class State { CLEAN, DIRTY }

    private data class JournalEntry(
        val uuid: String,
        val sizeBytes: Long,
        var accessCount: Int,
        var lastAccessedMs: Long,
        var state: State
    )

    // ── Storage ──────────────────────────────────────────────────────────────────

    private val cacheDir: File = File(context.cacheDir, "disk_cache").also { it.mkdirs() }
    private val journalFile: File = File(cacheDir, "journal.json")

    // In-memory journal mirror
    private val journal = mutableMapOf<String, JournalEntry>()
    private var currentSizeBytes: Long = 0L

    init {
        loadJournal()
        pruneDirtyEntries()
    }

    // ── Cache interface ──────────────────────────────────────────────────────────

    @Synchronized
    override fun get(key: String): ByteArray? {
        val entry = journal[key] ?: return null
        val file = File(cacheDir, entry.uuid)
        if (!file.exists()) {
            // "Zombie journal" – file was deleted externally; clean up
            journal.remove(key)
            currentSizeBytes -= entry.sizeBytes
            saveJournal()
            return null
        }
        val data = file.readBytes()
        journal[key] = entry.copy(
            accessCount = entry.accessCount + 1,
            lastAccessedMs = System.currentTimeMillis()
        )
        saveJournal()
        return data
    }

    @Synchronized
    override fun put(key: String, value: ByteArray) {
        // Remove old entry for this key if present
        journal[key]?.let { old ->
            File(cacheDir, old.uuid).delete()
            currentSizeBytes -= old.sizeBytes
        }

        if (currentSizeBytes + value.size > maxSizeBytes) {
            evict(currentSizeBytes + value.size)
        }

        val uuid = UUID.randomUUID().toString()
        val file = File(cacheDir, uuid)

        // Mark DIRTY before writing
        journal[key] = JournalEntry(
            uuid = uuid,
            sizeBytes = value.size.toLong(),
            accessCount = 1,
            lastAccessedMs = System.currentTimeMillis(),
            state = State.DIRTY
        )
        saveJournal()

        file.writeBytes(value)

        // Mark CLEAN after successful write
        journal[key] = journal[key]!!.copy(state = State.CLEAN)
        currentSizeBytes += value.size
        saveJournal()
    }

    @Synchronized
    override fun remove(key: String) {
        val entry = journal.remove(key) ?: return
        File(cacheDir, entry.uuid).delete()
        currentSizeBytes -= entry.sizeBytes
        saveJournal()
    }

    @Synchronized
    override fun clear() {
        journal.keys.toList().forEach { key ->
            journal[key]?.let { File(cacheDir, it.uuid).delete() }
        }
        journal.clear()
        currentSizeBytes = 0L
        saveJournal()
    }

    // ── Eviction ─────────────────────────────────────────────────────────────────

    private fun evict(neededBytes: Long) {
        val candidates = when (evictionPolicy) {
            EvictionPolicy.LRU -> journal.entries.sortedBy { it.value.lastAccessedMs }
            EvictionPolicy.LFU -> journal.entries.sortedBy { it.value.accessCount }
        }
        var size = currentSizeBytes
        for ((key, entry) in candidates) {
            if (size + (neededBytes - currentSizeBytes) <= maxSizeBytes) break
            File(cacheDir, entry.uuid).delete()
            journal.remove(key)
            size -= entry.sizeBytes
        }
        currentSizeBytes = size
    }

    // ── Journal persistence ───────────────────────────────────────────────────────

    private fun loadJournal() {
        if (!journalFile.exists()) return
        try {
            val root = JSONObject(journalFile.readText())
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.getJSONObject(key)
                val entry = JournalEntry(
                    uuid = obj.getString("uuid"),
                    sizeBytes = obj.getLong("size_bytes"),
                    accessCount = obj.getInt("access_count"),
                    lastAccessedMs = obj.getLong("last_accessed"),
                    state = if (obj.getString("state") == "CLEAN") State.CLEAN else State.DIRTY
                )
                journal[key] = entry
                currentSizeBytes += entry.sizeBytes
            }
        } catch (_: Exception) {
            // Corrupt journal – start fresh
            journal.clear()
            currentSizeBytes = 0L
        }
    }

    private fun saveJournal() {
        val root = JSONObject()
        for ((key, entry) in journal) {
            root.put(key, JSONObject().apply {
                put("uuid", entry.uuid)
                put("size_bytes", entry.sizeBytes)
                put("access_count", entry.accessCount)
                put("last_accessed", entry.lastAccessedMs)
                put("state", entry.state.name)
            })
        }
        journalFile.writeText(root.toString())
    }

    /** Remove DIRTY entries left by a previous crash and their orphaned files. */
    private fun pruneDirtyEntries() {
        val dirtyKeys = journal.filter { it.value.state == State.DIRTY }.keys.toList()
        for (key in dirtyKeys) {
            val entry = journal.remove(key)!!
            File(cacheDir, entry.uuid).delete()
            currentSizeBytes -= entry.sizeBytes
        }
        if (dirtyKeys.isNotEmpty()) saveJournal()
    }
}

