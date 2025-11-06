package org.example

/**
 * A buffer for reading and writing individual bits to/from a byte array.
 * Supports variable-length bit sequences for efficient binary encoding.
 */
class BitBuffer {
    private val bytes = mutableListOf<Byte>()
    private var currentByte: Int = 0
    private var bitPosition: Int = 0 // Position within current byte (0-7)

    /**
     * Writes the specified number of bits from value to the buffer.
     * Bits are written from most significant to least significant.
     *
     * @param value the value to write
     * @param numBits the number of bits to write (1-32)
     * @throws IllegalArgumentException if numBits is out of range
     */
    fun writeBits(value: Int, numBits: Int) {
        require(numBits in 1..32) { "numBits must be between 1 and 32" }

        // Write bits from most significant to least significant
        for (i in numBits - 1 downTo 0) {
            val bit = (value shr i) and 1
            currentByte = (currentByte shl 1) or bit
            bitPosition++

            // When we've filled a byte, add it to the list
            if (bitPosition == 8) {
                bytes.add(currentByte.toByte())
                currentByte = 0
                bitPosition = 0
            }
        }
    }

    /**
     * Flushes any remaining bits in the current byte to the buffer.
     * Pads with zeros if necessary.
     */
    fun flush() {
        if (bitPosition > 0) {
            // Pad remaining bits with zeros
            currentByte = currentByte shl (8 - bitPosition)
            bytes.add(currentByte.toByte())
            currentByte = 0
            bitPosition = 0
        }
    }

    /**
     * Returns the buffer contents as a byte array.
     * Automatically flushes any remaining bits.
     *
     * @return byte array containing all written bits
     */
    fun toByteArray(): ByteArray {
        flush()
        return bytes.toByteArray()
    }

    /**
     * Returns the number of complete bytes written.
     *
     * @return number of bytes
     */
    fun size(): Int = bytes.size
}

/**
 * A reader for extracting variable-length bit sequences from a byte array.
 */
class BitReader(private val bytes: ByteArray) {
    private var bytePosition: Int = 0
    private var bitPosition: Int = 0 // Position within current byte (0-7)

    /**
     * Reads the specified number of bits from the buffer.
     * Returns the bits as an integer value.
     *
     * @param numBits the number of bits to read (1-32)
     * @return the integer value of the bits read
     * @throws IllegalArgumentException if numBits is out of range
     * @throws IllegalStateException if attempting to read past end of buffer
     */
    fun readBits(numBits: Int): Int {
        require(numBits in 1..32) { "numBits must be between 1 and 32" }

        var result = 0

        for (i in 0 until numBits) {
            if (bytePosition >= bytes.size) {
                throw IllegalStateException("Attempting to read past end of buffer")
            }

            // Get current byte and extract bit at current position
            val currentByte = bytes[bytePosition].toInt() and 0xFF
            val bit = (currentByte shr (7 - bitPosition)) and 1

            result = (result shl 1) or bit
            bitPosition++

            // Move to next byte when current byte is exhausted
            if (bitPosition == 8) {
                bytePosition++
                bitPosition = 0
            }
        }

        return result
    }

    /**
     * Checks if there are more bits available to read.
     *
     * @return true if more bits are available
     */
    fun hasMoreBits(): Boolean {
        return bytePosition < bytes.size
    }

    /**
     * Returns the current position in the buffer (in bits).
     *
     * @return bit position
     */
    fun position(): Int = bytePosition * 8 + bitPosition
}