package com.example.filedownloadlibrary.CacheLibrary.cachelib.memory

/**
 * In-memory LRU cache backed by a Doubly Linked List + HashMap.
 *
 * - HashMap gives O(1) lookup by key.
 * - Doubly Linked List maintains access order: most-recently-used at head, least at tail.
 * - On access: move node to head in O(1).
 * - On eviction: remove from tail in O(1).
 *
 * This is the data structure recommended in the article for the in-memory store.
 */
class InMemoryCache(private val maxSizeBytes: Long) {

    private class Node(
        val key: String,
        var value: ByteArray,
        var prev: Node? = null,
        var next: Node? = null
    )

    private val map = HashMap<String, Node>()

    // Sentinel head and tail for the doubly linked list
    private val head = Node("", ByteArray(0))
    private val tail = Node("", ByteArray(0))

    private var currentSizeBytes: Long = 0L

    init {
        head.next = tail
        tail.prev = head
    }

    @Synchronized
    fun get(key: String): ByteArray? {
        val node = map[key] ?: return null
        moveToHead(node)
        return node.value
    }

    @Synchronized
    fun put(key: String, value: ByteArray) {
        val existing = map[key]
        if (existing != null) {
            currentSizeBytes -= existing.value.size
            existing.value = value
            currentSizeBytes += value.size
            moveToHead(existing)
        } else {
            val node = Node(key, value)
            map[key] = node
            addToHead(node)
            currentSizeBytes += value.size
        }
    }

    @Synchronized
    fun remove(key: String) {
        val node = map.remove(key) ?: return
        removeNode(node)
        currentSizeBytes -= node.value.size
    }

    /**
     * Evict items from the tail (LRU end) until size is within the limit.
     * Returns the list of evicted keys.
     */
    @Synchronized
    fun evictToSize(targetSize: Long): List<String> {
        val evicted = mutableListOf<String>()
        while (currentSizeBytes > targetSize && tail.prev != head) {
            val lru = tail.prev!!
            removeNode(lru)
            map.remove(lru.key)
            currentSizeBytes -= lru.value.size
            evicted.add(lru.key)
        }
        return evicted
    }

    @Synchronized
    fun clear() {
        map.clear()
        head.next = tail
        tail.prev = head
        currentSizeBytes = 0
    }

    @Synchronized
    fun currentSize(): Long = currentSizeBytes

    @Synchronized
    fun keys(): Set<String> = map.keys.toSet()

    private fun addToHead(node: Node) {
        node.prev = head
        node.next = head.next
        head.next?.prev = node
        head.next = node
    }

    private fun removeNode(node: Node) {
        node.prev?.next = node.next
        node.next?.prev = node.prev
        node.prev = null
        node.next = null
    }

    private fun moveToHead(node: Node) {
        removeNode(node)
        addToHead(node)
    }
}
