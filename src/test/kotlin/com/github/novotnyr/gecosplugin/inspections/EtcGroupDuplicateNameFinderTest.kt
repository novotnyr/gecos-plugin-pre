package com.github.novotnyr.gecosplugin.inspections

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EtcGroupDuplicateNameFinderTest {
    @Test
    fun findsDuplicateGroupNamesWithLineColumnsAndTextRanges() {
        val text = """
            root:x:0:
            wheel:x:10:
            staff:x:20:
            wheel:x:30:
        """.trimIndent()

        val duplicates = EtcGroupDuplicateNameFinder.findDuplicates(text)

        assertEquals(
            listOf(
                EtcGroupDuplicateNameFinder.DuplicateGroupName(
                    name = "wheel",
                    line = 4,
                    columnStart = 1,
                    columnEnd = 5,
                    textRangeStart = 34,
                    textRangeEnd = 39,
                )
            ),
            duplicates
        )
    }

    @Test
    fun supportsWindowsLineEndings() {
        val duplicates = EtcGroupDuplicateNameFinder.findDuplicates("users:x:100:\r\nusers:x:101:\r\n")

        assertEquals(1, duplicates.size)
        assertEquals("users", duplicates.single().name)
        assertEquals(2, duplicates.single().line)
    }

    @Test
    fun returnsEmptyListWhenGroupNamesAreUnique() {
        val duplicates = EtcGroupDuplicateNameFinder.findDuplicates("root:x:0:\nusers:x:100:\n")

        assertTrue(duplicates.isEmpty())
    }
}
