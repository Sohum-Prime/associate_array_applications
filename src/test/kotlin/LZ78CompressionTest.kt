package org.example

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach

/**
 * Comprehensive test suite for LZ78 compression algorithm.
 * Tests encoding, decoding, edge cases, and various input types.
 */
class LZ78CompressionTest {

    private lateinit var lz78: LZ78Compression

    @BeforeEach
    fun setup() {
        lz78 = LZ78Compression()
    }

    // ========== Basic Functionality Tests ==========

    @Test
    fun `test empty string compression`() {
        val input = ""
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test single character compression`() {
        val input = "A"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test two character compression`() {
        val input = "AB"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test example from notes`() {
        val input = "AABABBBABAABABBBABBABB"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test phrase parsing matches notes example`() {
        val input = "AABABBBABAABABBBABBABB"
        val parsing = lz78.showParsing(input)

        // Should parse as: A|AB|ABB|B|ABA|ABAB|BB|ABBA|BB
        val phrases = parsing.split(" | ")
        assertEquals(9, phrases.size)
        assertEquals("A", phrases[0])
        assertEquals("AB", phrases[1])
        assertEquals("ABB", phrases[2])
        assertEquals("B", phrases[3])
        assertEquals("ABA", phrases[4])
        assertEquals("ABAB", phrases[5])
        assertEquals("BB", phrases[6])
        assertEquals("ABBA", phrases[7])
        assertEquals("BB", phrases[8])
    }

    // ========== Repetitive Pattern Tests ==========

    @Test
    fun `test highly repetitive pattern`() {
        val input = "ABABABABABABABABABABAB"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test all same character`() {
        val input = "AAAAAAAAAA"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test alternating characters`() {
        val input = "ABABABABAB"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Text and Alphabet Tests ==========

    @Test
    fun `test lowercase english text`() {
        val input = "the quick brown fox jumps over the lazy dog"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test mixed case text`() {
        val input = "Hello World! This is a Test."
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test text with punctuation`() {
        val input = "Hello, World! How are you? I'm fine, thanks."
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test numbers and symbols`() {
        val input = "1234567890!@#$%^&*()"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test unicode characters`() {
        val input = "Hello 世界 🌍"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Edge Cases ==========

    @Test
    fun `test string with newlines`() {
        val input = "Line 1\nLine 2\nLine 3"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test string with tabs`() {
        val input = "Column1\tColumn2\tColumn3"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test string with spaces`() {
        val input = "   spaces   everywhere   "
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Compression Ratio Tests ==========

    @Test
    fun `test compression ratio for repetitive data`() {
        val baseString = "ABABABAB"
        val repetitions = 10 // Very repetitive
        val input = buildString {
            repeat(repetitions) {
                append(baseString)
            }
        }
        val result = lz78.compressWithStats(input)

        // Should achieve some compression on repetitive data
        assertTrue(result.compressionRatio <= 1.0)
        assertEquals(input, lz78.decompress(result.compressed))
    }

    @Test
    fun `test compression stats are calculated`() {
        val input = "AABABBBABAABABBBABBABB"
        val result = lz78.compressWithStats(input)

        assertTrue(result.originalSize > 0)
        assertTrue(result.compressedSize > 0)
        assertTrue(result.compressionRatio >= 0.0)
        assertTrue(result.spaceSavings >= 0.0)
    }

    // ========== Large Input Tests ==========

    @Test
    fun `test longer text document`() {
        val input = """
            The LZ78 algorithm works by constructing a dictionary of substrings,
            which we will call phrases, that have appeared in the text. The LZ78
            algorithm constructs its dictionary on the fly, only going through the data
            once. This is a great advantage in that you don't have to receive the entire
            document before starting to encode it.
        """.trimIndent()

        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test random-like string`() {
        val input = "qwertyuiopasdfghjklzxcvbnm1234567890"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test long repetitive pattern`() {
        val pattern = "ABCDEFGH"
        val input = pattern.repeat(100)

        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Multiple Compression/Decompression Tests ==========

    @Test
    fun `test multiple compressions of same string`() {
        val input = "test string"

        val compressed1 = lz78.compress(input)
        val compressed2 = lz78.compress(input)

        // Should produce identical output
        assertArrayEquals(compressed1, compressed2)

        assertEquals(input, lz78.decompress(compressed1))
        assertEquals(input, lz78.decompress(compressed2))
    }

    @Test
    fun `test compress and decompress multiple times`() {
        val input = "original data"

        val compressed = lz78.compress(input)
        val decompressed1 = lz78.decompress(compressed)
        val decompressed2 = lz78.decompress(compressed)

        assertEquals(input, decompressed1)
        assertEquals(input, decompressed2)
    }

    // ========== Special Pattern Tests ==========

    @Test
    fun `test increasing length patterns`() {
        val input = "A" + "AB" + "ABC" + "ABCD" + "ABCDE"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test nested repetitions`() {
        val input = "AABBAABBAABB"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    @Test
    fun `test binary-like string`() {
        val input = "0011010011110101010100110011"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Specific Dictionary Tests ==========

    @Test
    fun `test dictionary builds correctly for simple pattern`() {
        val input = "AAAA"
        val parsing = lz78.showParsing(input)

        // Should parse as A | AA | AAA or similar progressive pattern
        assertTrue(parsing.isNotEmpty())
        assertEquals(input, lz78.decompress(lz78.compress(input)))
    }

    @Test
    fun `test no repeated phrases at end`() {
        val input = "ABCDEFG"
        val compressed = lz78.compress(input)
        val decompressed = lz78.decompress(compressed)

        assertEquals(input, decompressed)
    }

    // ========== Idempotency Tests ==========

    @Test
    fun `test double compression is not beneficial`() {
        val input = "ABABABABAB"

        val compressed1 = lz78.compress(input)
        val compressed2 = lz78.compress(String(compressed1, Charsets.ISO_8859_1))

        // Double compression usually doesn't help (may even increase size)
        // Just verify it doesn't crash
        assertTrue(compressed2.isNotEmpty())
    }

    // ========== Roundtrip Tests ==========

    @Test
    fun `test roundtrip with various strings`() {
        val testStrings = listOf(
            "A",
            "AB",
            "ABC",
            "AAAA",
            "ABAB",
            "ABCABC",
            "Hello World",
            "123456",
            "!@#$%",
            "The quick brown fox",
            ""
        )

        for (input in testStrings) {
            val compressed = lz78.compress(input)
            val decompressed = lz78.decompress(compressed)
            assertEquals(input, decompressed, "Failed for input: $input")
        }
    }
}