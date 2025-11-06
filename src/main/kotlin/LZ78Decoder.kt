package org.example

/**
 * Decoder for the LZ78 decompression algorithm.
 * Reconstructs the original string from the compressed binary format
 * by rebuilding the dictionary in the same order as the encoder.
 */
class LZ78Decoder {

    /**
     * Decodes compressed data back to the original string.
     *
     * @param compressed the compressed byte array from LZ78Encoder
     * @return the decompressed original string
     * @throws IllegalStateException if the compressed data is invalid
     */
    fun decode(compressed: ByteArray): String {
        if (compressed.isEmpty()) {
            return ""
        }

        val reader = BitReader(compressed)

        // Read metadata: alphabet size and character encoding
        val alphabetSize = reader.readBits(8)
        val charBits = reader.readBits(5)

        // Read alphabet
        val alphabet = CharArray(alphabetSize) {
            reader.readBits(16).toChar()
        }

        // Read number of phrases
        val numPhrases = reader.readBits(32)

        // Build dictionary while decoding
        val dictionary = mutableListOf<String>()
        val result = StringBuilder()

        for (phraseIndex in 0 until numPhrases) {
            // Calculate bits needed for reference index
            val dictSize = phraseIndex + 1
            val refBits = maxOf(1, ceilLog2(dictSize))

            // Read reference index
            val referenceIndex = reader.readBits(refBits)

            // Read character or null marker
            val isNull = reader.readBits(1) == 1

            val phrase: String
            if (!isNull) {
                val charIndex = reader.readBits(charBits)
                val nextChar = alphabet[charIndex]

                // Reconstruct phrase: prefix + new character
                phrase = if (referenceIndex == 0) {
                    nextChar.toString()
                } else {
                    dictionary[referenceIndex - 1] + nextChar
                }

                dictionary.add(phrase)
                result.append(phrase)
            } else {
                // Null character means we're referencing an existing phrase
                if (referenceIndex > 0 && referenceIndex <= dictionary.size) {
                    phrase = dictionary[referenceIndex - 1]
                    result.append(phrase)
                }
            }
        }

        return result.toString()
    }

    /**
     * Calculates ceiling of log base 2 of n.
     *
     * @param n the number
     * @return ⌈log₂(n)⌉
     */
    private fun ceilLog2(n: Int): Int {
        if (n <= 1) return 1
        var bits = 0
        var value = n - 1
        while (value > 0) {
            bits++
            value = value shr 1
        }
        return bits
    }
}