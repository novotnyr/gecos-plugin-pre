package com.github.novotnyr.gecosplugin.inspections

internal object EtcGroupDuplicateNameFinder {
    const val GROUP_FILE_NAME: String = "group"
    const val ETC_DIRECTORY_NAME: String = "etc"

    fun findDuplicates(text: String): List<DuplicateGroupName> {
        val groupNames = mutableSetOf<String>()
        val duplicates = mutableListOf<DuplicateGroupName>()
        var lineStart = 0
        var lineNumber = 1

        while (lineStart < text.length) {
            val newline = text.indexOf('\n', lineStart)
            val lineEnd = if (newline == -1) text.length else newline
            val line = text.substring(lineStart, lineEnd).removeSuffix("\r")
            val separator = line.indexOf(':')

            if (separator > 0) {
                val groupName = line.substring(0, separator)
                if (!groupNames.add(groupName)) {
                    duplicates += DuplicateGroupName(
                        name = groupName,
                        line = lineNumber,
                        columnStart = 1,
                        columnEnd = separator,
                        textRangeStart = lineStart,
                        textRangeEnd = lineStart + separator,
                    )
                }
            }

            if (newline == -1) break
            lineStart = newline + 1
            lineNumber++
        }

        return duplicates
    }

    data class DuplicateGroupName(
        val name: String,
        val line: Int,
        val columnStart: Int,
        val columnEnd: Int,
        val textRangeStart: Int,
        val textRangeEnd: Int,
    )
}
