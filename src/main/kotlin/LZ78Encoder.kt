package org.example

/**
 * Encoder for the LZ78 compression algorithm.
 * Builds a dictionary of phrases on-the-fly and encodes the input as
 * (reference_index, next_character) pairs in binary format.
 */
class LZ78Encoder {

    /**
     * Represents a single encoded phrase in the LZ78 dictionary.
     *
     * @property referenceIndex index of the prefix phrase (0 for empty prefix)
     * @property nextChar the character that extends the prefix phrase
     */
    data class EncodedPhrase(val referenceIndex: Int, val nextChar: Char?)

    /**
     * Encodes the input string using LZ78 compression.
     * Returns the encoded data as a byte array.
     *
     * @param input the string to compress
     * @return compressed byte array
     */
    fun encode(input: String): ByteArray {
        if (input.isEmpty()) {
            return ByteArray(0)
        }

        val phrases = parseIntoPhrases(input)
        return encodePhrases(phrases, input)
    }

    /**
     * Parses the input string into LZ78 phrases using greedy parsing.
     * Each phrase is the longest previously seen phrase plus one new character.
     *
     * @param input the string to parse
     * @return list of encoded phrases
     */
    private fun parseIntoPhrases(input: String): List<EncodedPhrase> {
        val phrases = mutableListOf<EncodedPhrase>()
        val dictionary = HashTableAssociativeArray<String, Int>()

        var i = 0
        var currentPhrase = ""
        var lastMatchIndex = 0

        while (i < input.length) {
            currentPhrase += input[i]

            if (currentPhrase in dictionary) {
                // We've seen this phrase before, keep extending
                lastMatchIndex = dictionary[currentPhrase]!!
                i++
            } else {
                // New phrase found
                val phraseIndex = phrases.size + 1
                dictionary[currentPhrase] = phraseIndex

                // Encode as (prefix_index, new_character)
                val prefix = currentPhrase.dropLast(1)
                val referenceIndex = if (prefix.isEmpty()) 0 else dictionary[prefix]!!
                val nextChar = currentPhrase.last()

                phrases.add(EncodedPhrase(referenceIndex, nextChar))

                // Reset for next phrase
                currentPhrase = ""
                lastMatchIndex = 0
                i++
            }
        }

        // Handle case where input ends with a complete phrase we've seen before
        if (currentPhrase.isNotEmpty() && currentPhrase in dictionary) {
            // Add reference to existing phrase with null character
            phrases.add(EncodedPhrase(lastMatchIndex, null))
        }

        return phrases
    }

    /**
     * Encodes the list of phrases into a binary format.
     * Uses variable-length encoding for reference indices based on dictionary size.
     *
     * @param phrases the list of encoded phrases
     * @param input the original input (used to determine alphabet)
     * @return byte array containing the binary encoding
     */
    private fun encodePhrases(phrases: List<EncodedPhrase>, input: String): ByteArray {
        val buffer = BitBuffer()

        // Determine alphabet and character encoding size
        val alphabet = input.toSet().sorted()
        val charBits = maxOf(1, ceilLog2(alphabet.size))
        val charToIndex = alphabet.withIndex().associate { it.value to it.index }

        // Write metadata: alphabet size and alphabet
        buffer.writeBits(alphabet.size, 8) // Support up to 256 unique characters
        buffer.writeBits(charBits, 5) // Number of bits per character (up to 31)

        // Write alphabet
        for (char in alphabet) {
            buffer.writeBits(char.code, 16) // Unicode character
        }

        // Write number of phrases
        buffer.writeBits(phrases.size, 32)

        // Encode each phrase
        for ((index, phrase) in phrases.withIndex()) {
            // Calculate bits needed for reference index
            val dictSize = index + 1 // Number of phrases in dictionary so far
            val refBits = maxOf(1, ceilLog2(dictSize))

            // Write reference index
            buffer.writeBits(phrase.referenceIndex, refBits)

            // Write character (or marker for null)
            if (phrase.nextChar != null) {
                buffer.writeBits(0, 1) // Not null
                val charIndex = charToIndex[phrase.nextChar]!!
                buffer.writeBits(charIndex, charBits)
            } else {
                buffer.writeBits(1, 1) // Null marker
            }
        }

        return buffer.toByteArray()
    }

    /**
     * Returns a human-readable representation of the parsing process.
     * Useful for debugging and understanding how the algorithm works.
     *
     * @param input the string to parse
     * @return string showing the phrase breakdown
     */
    fun showParsing(input: String): String {
        if (input.isEmpty()) return ""

        val phrases = parseIntoPhrases(input)
        val result = StringBuilder()

        var position = 0
        for (phrase in phrases) {
            // Reconstruct phrase string
            val phraseStr = if (phrase.nextChar != null) {
                reconstructPhrase(phrases, phrases.indexOf(phrase))
            } else {
                // Reference to existing phrase
                reconstructPhrase(phrases, phrase.referenceIndex - 1)
            }

            result.append(phraseStr)
            if (position < phrases.size - 1) {
                result.append(" | ")
            }
            position++
        }

        return result.toString()
    }

    /**
     * Reconstructs the actual phrase string from an encoded phrase.
     *
     * @param phrases list of all phrases
     * @param index index of phrase to reconstruct
     * @return the reconstructed phrase string
     */
    private fun reconstructPhrase(phrases: List<EncodedPhrase>, index: Int): String {
        if (index < 0 || index >= phrases.size) return ""

        val phrase = phrases[index]
        if (phrase.referenceIndex == 0) {
            return phrase.nextChar?.toString() ?: ""
        }

        val prefix = reconstructPhrase(phrases, phrase.referenceIndex - 1)
        return prefix + (phrase.nextChar?.toString() ?: "")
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