package org.example

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach

/**
 * Comprehensive test suite for HashTableAssociativeArray implementation.
 * Tests basic operations, edge cases, collision handling, and rehashing.
 */
class AssociativeArrayTest {

    private lateinit var map: HashTableAssociativeArray<String, Int>

    @BeforeEach
    fun setup() {
        map = HashTableAssociativeArray()
    }

    // ========== Basic Operations Tests ==========

    @Test
    fun `test empty map has size zero`() {
        assertEquals(0, map.size())
    }

    @Test
    fun `test insert single element`() {
        map["key1"] = 100
        assertEquals(1, map.size())
        assertEquals(100, map["key1"])
    }

    @Test
    fun `test insert multiple elements`() {
        map["key1"] = 100
        map["key2"] = 200
        map["key3"] = 300

        assertEquals(3, map.size())
        assertEquals(100, map["key1"])
        assertEquals(200, map["key2"])
        assertEquals(300, map["key3"])
    }

    @Test
    fun `test update existing key`() {
        map["key1"] = 100
        assertEquals(100, map["key1"])

        map["key1"] = 999
        assertEquals(999, map["key1"])
        assertEquals(1, map.size()) // Size shouldn't change
    }

    @Test
    fun `test get nonexistent key returns null`() {
        assertNull(map["nonexistent"])
    }

    @Test
    fun `test contains returns true for existing keys`() {
        map["key1"] = 100
        assertTrue("key1" in map)
    }

    @Test
    fun `test contains returns false for nonexistent keys`() {
        assertFalse("nonexistent" in map)
    }

    // ========== Remove Tests ==========

    @Test
    fun `test remove existing key`() {
        map["key1"] = 100
        map["key2"] = 200

        assertTrue(map.remove("key1"))
        assertEquals(1, map.size())
        assertNull(map["key1"])
        assertEquals(200, map["key2"])
    }

    @Test
    fun `test remove nonexistent key returns false`() {
        assertFalse(map.remove("nonexistent"))
        assertEquals(0, map.size())
    }

    @Test
    fun `test remove from empty map`() {
        assertFalse(map.remove("key1"))
    }

    @Test
    fun `test remove all elements`() {
        map["key1"] = 100
        map["key2"] = 200
        map["key3"] = 300

        assertTrue(map.remove("key1"))
        assertTrue(map.remove("key2"))
        assertTrue(map.remove("key3"))

        assertEquals(0, map.size())
    }

    // ========== KeyValuePairs Tests ==========

    @Test
    fun `test keyValuePairs on empty map`() {
        val pairs = map.keyValuePairs()
        assertTrue(pairs.isEmpty())
    }

    @Test
    fun `test keyValuePairs returns all elements`() {
        map["key1"] = 100
        map["key2"] = 200
        map["key3"] = 300

        val pairs = map.keyValuePairs()
        assertEquals(3, pairs.size)

        val pairMap = pairs.toMap()
        assertEquals(100, pairMap["key1"])
        assertEquals(200, pairMap["key2"])
        assertEquals(300, pairMap["key3"])
    }

    // ========== Collision Handling Tests ==========

    @Test
    fun `test handling collisions with custom keys`() {
        // Create keys that will collide
        val key1 = CollidingKey("a", 1)
        val key2 = CollidingKey("b", 1)
        val key3 = CollidingKey("c", 1)

        val collisionMap = HashTableAssociativeArray<CollidingKey, String>()
        collisionMap[key1] = "value1"
        collisionMap[key2] = "value2"
        collisionMap[key3] = "value3"

        assertEquals(3, collisionMap.size())
        assertEquals("value1", collisionMap[key1])
        assertEquals("value2", collisionMap[key2])
        assertEquals("value3", collisionMap[key3])
    }

    @Test
    fun `test remove from chain with collisions`() {
        val key1 = CollidingKey("a", 1)
        val key2 = CollidingKey("b", 1)
        val key3 = CollidingKey("c", 1)

        val collisionMap = HashTableAssociativeArray<CollidingKey, String>()
        collisionMap[key1] = "value1"
        collisionMap[key2] = "value2"
        collisionMap[key3] = "value3"

        // Remove middle element
        assertTrue(collisionMap.remove(key2))
        assertEquals(2, collisionMap.size())
        assertNull(collisionMap[key2])
        assertEquals("value1", collisionMap[key1])
        assertEquals("value3", collisionMap[key3])
    }

    // ========== Rehashing Tests ==========

    @Test
    fun `test rehashing occurs with many insertions`() {
        // Insert enough elements to trigger rehash (initial capacity 11, load factor 0.75)
        for (i in 1..100) {
            map["key$i"] = i
        }

        assertEquals(100, map.size())

        // Verify all elements are still accessible
        for (i in 1..100) {
            assertEquals(i, map["key$i"])
        }
    }

    @Test
    fun `test rehashing preserves all data`() {
        val testData = (1..50).associateBy({ "key$it" }, { it * 10 })

        testData.forEach { (k, v) -> map[k] = v }

        testData.forEach { (k, v) ->
            assertEquals(v, map[k], "Value for $k should be preserved after rehashing")
        }
    }

    // ========== Different Data Type Tests ==========

    @Test
    fun `test with integer keys`() {
        val intMap = HashTableAssociativeArray<Int, String>()
        intMap[1] = "one"
        intMap[2] = "two"
        intMap[3] = "three"

        assertEquals("one", intMap[1])
        assertEquals("two", intMap[2])
        assertEquals("three", intMap[3])
    }

    @Test
    fun `test with custom object values`() {
        data class Person(val name: String, val age: Int)

        val personMap = HashTableAssociativeArray<String, Person>()
        personMap["alice"] = Person("Alice", 30)
        personMap["bob"] = Person("Bob", 25)

        assertEquals("Alice", personMap["alice"]?.name)
        assertEquals(30, personMap["alice"]?.age)
        assertEquals("Bob", personMap["bob"]?.name)
    }

    @Test
    fun `test with null values`() {
        val nullableMap = HashTableAssociativeArray<String, String?>()
        nullableMap["key1"] = null
        nullableMap["key2"] = "value2"

        assertTrue("key1" in nullableMap)
        assertNull(nullableMap["key1"])
        assertEquals("value2", nullableMap["key2"])
    }

    // ========== Edge Cases ==========

    @Test
    fun `test with empty string key`() {
        map[""] = 100
        assertEquals(100, map[""])
        assertTrue("" in map)
    }

    @Test
    fun `test overwrite and remove same key multiple times`() {
        map["key1"] = 100
        map["key1"] = 200
        map["key1"] = 300
        assertEquals(300, map["key1"])

        assertTrue(map.remove("key1"))
        assertFalse(map.remove("key1"))
        assertNull(map["key1"])

        map["key1"] = 400
        assertEquals(400, map["key1"])
    }

    @Test
    fun `test with initial capacity`() {
        val customMap = HashTableAssociativeArray<String, Int>(initialCapacity = 5)
        for (i in 1..10) {
            customMap["key$i"] = i
        }
        assertEquals(10, customMap.size())
    }

    // ========== Large Scale Tests ==========

    @Test
    fun `test with large number of elements`() {
        val largeMap = HashTableAssociativeArray<Int, Int>()
        val n = 10000

        // Insert
        for (i in 1..n) {
            largeMap[i] = i * 2
        }
        assertEquals(n, largeMap.size())

        // Verify
        for (i in 1..n) {
            assertEquals(i * 2, largeMap[i])
        }

        // Remove half
        for (i in 1..n step 2) {
            assertTrue(largeMap.remove(i))
        }
        assertEquals(n / 2, largeMap.size())

        // Verify remaining
        for (i in 2..n step 2) {
            assertEquals(i * 2, largeMap[i])
        }
    }

    @Test
    fun `test keyValuePairs with complex data`() {
        map["apple"] = 5
        map["banana"] = 3
        map["cherry"] = 8

        val pairs = map.keyValuePairs()
        val sortedPairs = pairs.sortedBy { it.first }

        assertEquals(3, sortedPairs.size)
        assertTrue(sortedPairs.any { it.first == "apple" && it.second == 5 })
        assertTrue(sortedPairs.any { it.first == "banana" && it.second == 3 })
        assertTrue(sortedPairs.any { it.first == "cherry" && it.second == 8 })
    }

    // ========== Prime Number Utility Tests ==========

    @Test
    fun `test isPrime utility function`() {
        assertTrue(HashTableAssociativeArray.isPrime(2))
        assertTrue(HashTableAssociativeArray.isPrime(3))
        assertTrue(HashTableAssociativeArray.isPrime(11))
        assertTrue(HashTableAssociativeArray.isPrime(23))
        assertTrue(HashTableAssociativeArray.isPrime(97))

        assertFalse(HashTableAssociativeArray.isPrime(1))
        assertFalse(HashTableAssociativeArray.isPrime(4))
        assertFalse(HashTableAssociativeArray.isPrime(9))
        assertFalse(HashTableAssociativeArray.isPrime(100))
    }

    // ========== Stress Tests ==========

    @Test
    fun `test alternating insert and remove`() {
        for (round in 1..5) {
            // Insert
            for (i in 1..20) {
                map["key$i"] = i
            }

            // Remove
            for (i in 1..20) {
                assertTrue(map.remove("key$i"))
            }

            assertEquals(0, map.size())
        }
    }

    @Test
    fun `test contains after remove`() {
        map["key1"] = 100
        assertTrue("key1" in map)

        map.remove("key1")
        assertFalse("key1" in map)
    }

    /**
     * Helper class for testing collision handling.
     * All instances with the same hashValue will collide.
     */
    private data class CollidingKey(val id: String, val hashValue: Int) {
        override fun hashCode(): Int = hashValue
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is CollidingKey) return false
            return id == other.id
        }
    }
}