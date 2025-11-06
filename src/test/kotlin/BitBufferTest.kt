package org.example

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

/**
 * Test suite for BitBuffer and BitReader classes.
 * Tests bit-level reading and writing operations.
 */
class BitBufferTest {

    // ========== BitBuffer Write Tests ==========

    @Test
    fun `test write single bit zero`() {
        val buffer = BitBuffer()
        buffer.writeBits(0, 1)

        val bytes = buffer.toByteArray()
        assertEquals(1, bytes.size)
        assertEquals(0, bytes[0].toInt() and 0x80) // First bit should be 0
    }

    @Test
    fun `test write single bit one`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)

        val bytes = buffer.toByteArray()
        assertEquals(1, bytes.size)
        assertNotEquals(0, bytes[0].toInt() and 0x80) // First bit should be 1
    }

    @Test
    fun `test write multiple bits`() {
        val buffer = BitBuffer()
        buffer.writeBits(5, 3) // 101 in binary

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(5, reader.readBits(3))
    }

    @Test
    fun `test write full byte`() {
        val buffer = BitBuffer()
        buffer.writeBits(255, 8) // 11111111

        val bytes = buffer.toByteArray()
        assertEquals(1, bytes.size)
        assertEquals(-1, bytes[0].toInt()) // All bits set
    }

    @Test
    fun `test write across byte boundary`() {
        val buffer = BitBuffer()
        buffer.writeBits(15, 4)  // 1111
        buffer.writeBits(15, 4)  // 1111
        buffer.writeBits(15, 4)  // 1111

        val bytes = buffer.toByteArray()
        assertEquals(2, bytes.size) // Should span 2 bytes
    }

    @Test
    fun `test write multiple values of different sizes`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)    // 1
        buffer.writeBits(2, 2)    // 10
        buffer.writeBits(7, 3)    // 111
        buffer.writeBits(15, 4)   // 1111

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(1, reader.readBits(1))
        assertEquals(2, reader.readBits(2))
        assertEquals(7, reader.readBits(3))
        assertEquals(15, reader.readBits(4))
    }

    @Test
    fun `test write zero bits throws exception`() {
        val buffer = BitBuffer()
        assertThrows<IllegalArgumentException> {
            buffer.writeBits(1, 0)
        }
    }

    @Test
    fun `test write too many bits throws exception`() {
        val buffer = BitBuffer()
        assertThrows<IllegalArgumentException> {
            buffer.writeBits(1, 33)
        }
    }

    // ========== BitReader Read Tests ==========

    @Test
    fun `test read single bit`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(1, reader.readBits(1))
    }

    @Test
    fun `test read multiple bits`() {
        val buffer = BitBuffer()
        buffer.writeBits(7, 3) // 111

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(7, reader.readBits(3))
    }

    @Test
    fun `test read full byte`() {
        val buffer = BitBuffer()
        buffer.writeBits(170, 8) // 10101010

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(170, reader.readBits(8))
    }

    @Test
    fun `test read across byte boundary`() {
        val buffer = BitBuffer()
        buffer.writeBits(255, 8)  // First byte
        buffer.writeBits(255, 8)  // Second byte

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        // Read 12 bits spanning both bytes
        val value = reader.readBits(12)
        assertEquals(0xFFF, value) // First 12 bits are all 1s
    }

    @Test
    fun `test read multiple values`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 2)
        buffer.writeBits(3, 3)
        buffer.writeBits(7, 4)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(1, reader.readBits(2))
        assertEquals(3, reader.readBits(3))
        assertEquals(7, reader.readBits(4))
    }

    @Test
    fun `test hasMoreBits`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertTrue(reader.hasMoreBits())
        reader.readBits(1)

        // After reading all meaningful bits, still returns true because of padding
        assertTrue(reader.hasMoreBits()) // Padding bits still available
    }

    @Test
    fun `test read past end throws exception`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        reader.readBits(8) // Read entire byte

        assertThrows<IllegalStateException> {
            reader.readBits(1) // Try to read beyond available data
        }
    }

    @Test
    fun `test read zero bits throws exception`() {
        val bytes = ByteArray(1)
        val reader = BitReader(bytes)

        assertThrows<IllegalArgumentException> {
            reader.readBits(0)
        }
    }

    @Test
    fun `test read too many bits throws exception`() {
        val bytes = ByteArray(4)
        val reader = BitReader(bytes)

        assertThrows<IllegalArgumentException> {
            reader.readBits(33)
        }
    }

    // ========== Roundtrip Tests ==========

    @Test
    fun `test roundtrip various bit patterns`() {
        val testCases = listOf(
            Pair(0, 1),
            Pair(1, 1),
            Pair(3, 2),
            Pair(7, 3),
            Pair(15, 4),
            Pair(31, 5),
            Pair(63, 6),
            Pair(127, 7),
            Pair(255, 8),
            Pair(1023, 10),
            Pair(65535, 16)
        )

        for ((value, bits) in testCases) {
            val buffer = BitBuffer()
            buffer.writeBits(value, bits)

            val bytes = buffer.toByteArray()
            val reader = BitReader(bytes)

            assertEquals(value, reader.readBits(bits),
                "Failed for value=$value, bits=$bits")
        }
    }

    @Test
    fun `test roundtrip sequence of values`() {
        val values = listOf(1, 3, 7, 15, 31, 63, 127, 255)
        val bits = listOf(1, 2, 3, 4, 5, 6, 7, 8)

        val buffer = BitBuffer()
        for (i in values.indices) {
            buffer.writeBits(values[i], bits[i])
        }

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        for (i in values.indices) {
            assertEquals(values[i], reader.readBits(bits[i]))
        }
    }

    @Test
    fun `test roundtrip with padding`() {
        val buffer = BitBuffer()
        buffer.writeBits(7, 3) // Only 3 bits, will be padded to 8

        val bytes = buffer.toByteArray()
        assertEquals(1, bytes.size)

        val reader = BitReader(bytes)
        assertEquals(7, reader.readBits(3))
        // Remaining 5 bits are padding (should be 0)
        assertEquals(0, reader.readBits(5))
    }

    // ========== Edge Cases ==========

    @Test
    fun `test empty buffer`() {
        val buffer = BitBuffer()
        val bytes = buffer.toByteArray()

        assertEquals(0, bytes.size)
    }

    @Test
    fun `test reader with empty array`() {
        val reader = BitReader(ByteArray(0))
        assertFalse(reader.hasMoreBits())
    }

    @Test
    fun `test position tracking`() {
        val buffer = BitBuffer()
        buffer.writeBits(1, 1)
        buffer.writeBits(1, 1)
        buffer.writeBits(1, 1)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(0, reader.position())
        reader.readBits(1)
        assertEquals(1, reader.position())
        reader.readBits(1)
        assertEquals(2, reader.position())
        reader.readBits(1)
        assertEquals(3, reader.position())
    }

    @Test
    fun `test large value write and read`() {
        val buffer = BitBuffer()
        val largeValue = 16777215 // 2^24 - 1
        buffer.writeBits(largeValue, 24)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(largeValue, reader.readBits(24))
    }

    @Test
    fun `test alternating bit pattern`() {
        val buffer = BitBuffer()
        buffer.writeBits(0xAAAAAAAA.toInt(), 32) // 10101010...

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        // Read as individual bits
        for (i in 0 until 32) {
            val expected = if (i % 2 == 0) 1 else 0
            assertEquals(expected, reader.readBits(1), "Bit $i incorrect")
        }
    }

    @Test
    fun `test sequential bit pattern`() {
        val buffer = BitBuffer()
        // Write 0000111100001111...
        buffer.writeBits(0x0F0F, 16)

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        assertEquals(0, reader.readBits(4))
        assertEquals(15, reader.readBits(4))
        assertEquals(0, reader.readBits(4))
        assertEquals(15, reader.readBits(4))
    }

    // ========== Stress Tests ==========

    @Test
    fun `test many small writes`() {
        val buffer = BitBuffer()

        // Write 1000 single bits
        for (i in 0 until 1000) {
            buffer.writeBits(i % 2, 1)
        }

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        // Read them back
        for (i in 0 until 1000) {
            assertEquals(i % 2, reader.readBits(1))
        }
    }

    @Test
    fun `test mixed size writes`() {
        val buffer = BitBuffer()

        // Write various sizes
        for (size in 1..16) {
            val value = (1 shl size) - 1 // All bits set for this size
            buffer.writeBits(value, size)
        }

        val bytes = buffer.toByteArray()
        val reader = BitReader(bytes)

        // Read them back
        for (size in 1..16) {
            val expected = (1 shl size) - 1
            assertEquals(expected, reader.readBits(size))
        }
    }
}