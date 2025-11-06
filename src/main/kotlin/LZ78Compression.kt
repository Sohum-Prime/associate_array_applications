package org.example

/**
 * Main interface for LZ78 lossless data compression.
 * Provides high-level compress and decompress functions that use
 * the LZ78 encoder and decoder implementations.
 */
class LZ78Compression {

    private val encoder = LZ78Encoder()
    private val decoder = LZ78Decoder()

    /**
     * Compresses a string using the LZ78 algorithm.
     *
     * @param input the string to compress
     * @return compressed data as a byte array
     */
    fun compress(input: String): ByteArray {
        return encoder.encode(input)
    }

    /**
     * Decompresses data that was compressed with LZ78.
     *
     * @param compressed the compressed byte array
     * @return the original decompressed string
     */
    fun decompress(compressed: ByteArray): String {
        return decoder.decode(compressed)
    }

    /**
     * Compresses and returns compression statistics.
     *
     * @param input the string to compress
     * @return CompressionResult containing compressed data and statistics
     */
    fun compressWithStats(input: String): CompressionResult {
        val originalSize = input.length * 16 // Assuming 16 bits per char (Unicode)
        val compressed = encoder.encode(input)
        val compressedSize = compressed.size * 8 // Size in bits

        val ratio = if (originalSize > 0) {
            compressedSize.toDouble() / originalSize
        } else {
            0.0
        }

        return CompressionResult(
            compressed = compressed,
            originalSize = originalSize,
            compressedSize = compressedSize,
            compressionRatio = ratio,
            spaceSavings = maxOf(0.0, 1.0 - ratio)
        )
    }

    /**
     * Shows the phrase parsing for educational/debugging purposes.
     *
     * @param input the string to parse
     * @return string representation of how input was parsed into phrases
     */
    fun showParsing(input: String): String {
        return encoder.showParsing(input)
    }

    /**
     * Result of compression including statistics.
     */
    data class CompressionResult(
        val compressed: ByteArray,
        val originalSize: Int,      // in bits
        val compressedSize: Int,    // in bits
        val compressionRatio: Double,
        val spaceSavings: Double
    ) {
        override fun toString(): String {
            return """
                Compression Statistics:
                  Original size: $originalSize bits (${originalSize / 8} bytes)
                  Compressed size: $compressedSize bits (${compressedSize / 8} bytes)
                  Compression ratio: ${"%.2f".format(compressionRatio * 100)}%
                  Space savings: ${"%.2f".format(spaceSavings * 100)}%
            """.trimIndent()
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is CompressionResult) return false
            return compressed.contentEquals(other.compressed) &&
                    originalSize == other.originalSize &&
                    compressedSize == other.compressedSize
        }

        override fun hashCode(): Int {
            var result = compressed.contentHashCode()
            result = 31 * result + originalSize
            result = 31 * result + compressedSize
            return result
        }
    }
}

/**
 * Example usage and demonstration of LZ78 compression.
 */
fun main() {
    val lz78 = LZ78Compression()

    // Example from the notes
    val input = "AABABBBABAABABBBABBABB"

    println("Original: $input")
    println("Length: ${input.length} characters")
    println()

    // Show how it's parsed
    println("Phrase parsing:")
    println(lz78.showParsing(input))
    println()

    // Compress with statistics
    val result = lz78.compressWithStats(input)
    println(result)
    println()

    // Decompress to verify
    val decompressed = lz78.decompress(result.compressed)
    println("Decompressed: $decompressed")
    println("Match: ${input == decompressed}")
    println()

    // Try with a more compressible string
    val repeated = "ABABABABABABABABABABAB"
    println("\nHighly repetitive example:")
    println("Original: $repeated")

    val result2 = lz78.compressWithStats(repeated)
    println(result2)

    val decompressed2 = lz78.decompress(result2.compressed)
    println("Decompressed: $decompressed2")
    println("Match: ${repeated == decompressed2}")
    println()

    // Try with text
    val text = "the quick brown fox jumps over the lazy dog"
    println("\nEnglish text example:")
    println("Original: $text")

    val result3 = lz78.compressWithStats(text)
    println(result3)

    val decompressed3 = lz78.decompress(result3.compressed)
    println("Decompressed: $decompressed3")
    println("Match: ${text == decompressed3}")
}