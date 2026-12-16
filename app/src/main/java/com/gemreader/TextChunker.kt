package com.gemreader

object TextChunker {
    fun split(text: String, maxChars: Int = 420): List<String> {
        val normalized = text.replace(Regex("\\s+"), " ").trim()
        if (normalized.isEmpty()) return emptyList()
        val sentences = Regex("(?<=[.!?])\\s+").split(normalized)
        val result = mutableListOf<String>()
        var current = StringBuilder()
        for (sentence in sentences) {
            if (sentence.length > maxChars) {
                if (current.isNotEmpty()) { result += current.toString(); current = StringBuilder() }
                sentence.chunked(maxChars).forEach { result += it }
            } else if (current.isNotEmpty() && current.length + sentence.length + 1 > maxChars) {
                result += current.toString(); current = StringBuilder(sentence)
            } else {
                if (current.isNotEmpty()) current.append(' ')
                current.append(sentence)
            }
        }
        if (current.isNotEmpty()) result += current.toString()
        return result
    }
}
