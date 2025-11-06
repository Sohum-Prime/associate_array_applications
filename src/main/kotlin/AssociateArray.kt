package org.example

/**
 * Represents a mapping of keys to values.
 * @param K the type of the keys
 * @param V the type of the values
 */
interface AssociativeArray<K, V> {
    /**
     * Insert the mapping from the key, [k], to the value, [v].
     * If the key already maps to a value, replace the mapping.
     */
    operator fun set(k: K, v: V)

    /**
     * @return true if [k] is a key in the associative array
     */
    operator fun contains(k: K): Boolean

    /**
     * @return the value associated with the key [k] or null if it doesn't exist
     */
    operator fun get(k: K): V?

    /**
     * Remove the key, [k], from the associative array
     * @param k the key to remove
     * @return true if the item was successfully removed and false if the element was not found
     */
    fun remove(k: K): Boolean

    /**
     * @return the number of elements stored in the hash table
     */
    fun size(): Int

    /**
     * @return the full list of key value pairs for the associative array
     */
    fun keyValuePairs(): List<Pair<K, V>>
}

/**
 * Implementation of an associative array using a hash table with separate chaining.
 * Uses the division method for hashing with prime-sized tables.
 * Automatically rehashes when load factor exceeds 0.75.
 *
 * @param K the type of the keys (must have valid hashCode implementation)
 * @param V the type of the values
 * @param initialCapacity the initial capacity of the hash table (will be adjusted to nearest prime)
 */
class HashTableAssociativeArray<K, V>(initialCapacity: Int = 11) : AssociativeArray<K, V> {

    /**
     * Internal node class representing a key-value pair in a chain.
     */
    private data class Node<K, V>(
        val key: K,
        var value: V,
        var next: Node<K, V>? = null
    )

    // Array of buckets, each bucket is the head of a linked list (chain)
    private var buckets: Array<Node<K, V>?> = arrayOfNulls(findNextPrime(initialCapacity))

    // Number of key-value pairs currently stored
    private var count: Int = 0

    // Load factor threshold for triggering rehash
    private val loadFactorThreshold = 0.75

    /**
     * Computes the bucket index for a given key.
     * Uses division method: hashCode() mod tableSize
     *
     * @param key the key to hash
     * @return the bucket index (0 to buckets.size - 1)
     */
    private fun hash(key: K): Int {
        // Handle null keys and ensure positive index
        val hashCode = key?.hashCode() ?: 0
        return (hashCode and Int.MAX_VALUE) % buckets.size
    }

    /**
     * Calculates the current load factor (size / capacity).
     *
     * @return the load factor as a Double
     */
    private fun loadFactor(): Double {
        return count.toDouble() / buckets.size
    }

    /**
     * Checks if rehashing is needed based on load factor.
     *
     * @return true if load factor exceeds threshold
     */
    private fun shouldRehash(): Boolean {
        return loadFactor() > loadFactorThreshold
    }

    /**
     * Rehashes the entire table to a larger size.
     * Creates a new table with approximately double the capacity (next prime),
     * and re-inserts all existing key-value pairs.
     */
    private fun rehash() {
        // Store old buckets
        val oldBuckets = buckets

        // Create new larger table (approximately double size, nearest prime)
        val newCapacity = findNextPrime(buckets.size * 2)
        buckets = arrayOfNulls(newCapacity)
        count = 0

        // Re-insert all elements from old table
        for (bucket in oldBuckets) {
            var current = bucket
            while (current != null) {
                set(current.key, current.value)
                current = current.next
            }
        }
    }

    /**
     * Insert the mapping from the key, [k], to the value, [v].
     * If the key already maps to a value, replace the mapping.
     *
     * Time Complexity: O(1) average case, O(n) worst case
     */
    override fun set(k: K, v: V) {
        val index = hash(k)
        var current = buckets[index]

        // Search for existing key in the chain
        while (current != null) {
            if (current.key == k) {
                // Key exists, update value
                current.value = v
                return
            }
            current = current.next
        }

        // Key doesn't exist, insert at head of chain
        val newNode = Node(k, v, buckets[index])
        buckets[index] = newNode
        count++

        // Check if rehashing is needed
        if (shouldRehash()) {
            rehash()
        }
    }

    /**
     * @return true if [k] is a key in the associative array
     *
     * Time Complexity: O(1) average case, O(n) worst case
     */
    override fun contains(k: K): Boolean {
        val index = hash(k)
        var current = buckets[index]

        // Search through the chain
        while (current != null) {
            if (current.key == k) {
                return true
            }
            current = current.next
        }

        return false
    }

    /**
     * @return the value associated with the key [k] or null if it doesn't exist
     *
     * Time Complexity: O(1) average case, O(n) worst case
     */
    override fun get(k: K): V? {
        val index = hash(k)
        var current = buckets[index]

        // Search through the chain
        while (current != null) {
            if (current.key == k) {
                return current.value
            }
            current = current.next
        }

        return null
    }

    /**
     * Remove the key, [k], from the associative array
     *
     * @param k the key to remove
     * @return true if the item was successfully removed and false if the element was not found
     *
     * Time Complexity: O(1) average case, O(n) worst case
     */
    override fun remove(k: K): Boolean {
        val index = hash(k)
        var current = buckets[index]
        var previous: Node<K, V>? = null

        // Search through the chain
        while (current != null) {
            if (current.key == k) {
                // Found the key, remove it
                if (previous == null) {
                    // Removing head of chain
                    buckets[index] = current.next
                } else {
                    // Removing from middle or end of chain
                    previous.next = current.next
                }
                count--
                return true
            }
            previous = current
            current = current.next
        }

        return false
    }

    /**
     * @return the number of elements stored in the hash table
     *
     * Time Complexity: O(1)
     */
    override fun size(): Int {
        return count
    }

    /**
     * @return the full list of key value pairs for the associative array
     *
     * Time Complexity: O(n)
     */
    override fun keyValuePairs(): List<Pair<K, V>> {
        val pairs = mutableListOf<Pair<K, V>>()

        // Iterate through all buckets
        for (bucket in buckets) {
            var current = bucket
            // Traverse each chain
            while (current != null) {
                pairs.add(Pair(current.key, current.value))
                current = current.next
            }
        }

        return pairs
    }

    /**
     * Returns a string representation of the associative array for debugging.
     * Shows the contents of each bucket and chain length.
     *
     * @return string representation
     */
    override fun toString(): String {
        val sb = StringBuilder()
        sb.append("HashTableAssociativeArray(size=$count, capacity=${buckets.size}, loadFactor=${"%.2f".format(loadFactor())})\n")

        for (i in buckets.indices) {
            var current = buckets[i]
            if (current != null) {
                sb.append("  Bucket $i: ")
                val items = mutableListOf<String>()
                while (current != null) {
                    items.add("${current.key}=${current.value}")
                    current = current.next
                }
                sb.append(items.joinToString(" -> "))
                sb.append("\n")
            }
        }

        return sb.toString()
    }

    companion object {
        /**
         * List of prime numbers suitable for hash table sizes.
         * Approximately doubles at each step.
         */
        private val PRIMES = listOf(
            11, 23, 53, 97, 193, 389, 769, 1543, 3079, 6151, 12289, 24593,
            49157, 98317, 196613, 393241, 786433, 1572869, 3145739, 6291469,
            12582917, 25165843, 50331653, 100663319, 201326611, 402653189,
            805306457, 1610612741
        )

        /**
         * Finds the next prime number greater than or equal to the given number.
         * Uses a predefined list of primes for efficiency.
         *
         * @param n the minimum capacity needed
         * @return the next prime number >= n
         */
        private fun findNextPrime(n: Int): Int {
            for (prime in PRIMES) {
                if (prime >= n) {
                    return prime
                }
            }
            // If we exceed our list, return the last prime (very large table)
            return PRIMES.last()
        }

        /**
         * Checks if a number is prime using trial division.
         * Used for testing and verification.
         *
         * @param n the number to check
         * @return true if n is prime
         */
        fun isPrime(n: Int): Boolean {
            if (n < 2) return false
            if (n == 2) return true
            if (n % 2 == 0) return false

            val sqrt = Math.sqrt(n.toDouble()).toInt()
            for (i in 3..sqrt step 2) {
                if (n % i == 0) return false
            }
            return true
        }
    }
}