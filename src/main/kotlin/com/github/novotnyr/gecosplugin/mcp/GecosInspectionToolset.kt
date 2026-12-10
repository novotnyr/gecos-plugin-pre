@file:Suppress("FunctionName", "unused")

package com.github.novotnyr.gecosplugin.mcp

import com.github.novotnyr.gecosplugin.inspections.EtcGroupDuplicateNameFinder
import com.intellij.mcpserver.McpToolset
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool
import com.intellij.mcpserver.annotations.McpToolHintValue
import com.intellij.mcpserver.annotations.McpToolHints
import com.intellij.mcpserver.mcpFail
import com.intellij.mcpserver.project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path

class GecosInspectionToolset : McpToolset {
    override fun isExperimental(): Boolean = false

    @McpTool
    @McpToolHints(
        readOnlyHint = McpToolHintValue.TRUE,
        destructiveHint = McpToolHintValue.FALSE,
        idempotentHint = McpToolHintValue.TRUE,
        openWorldHint = McpToolHintValue.FALSE,
    )
    @McpDescription(
        """
        |Inspect a project file with the same duplicate group-name logic as the Gecos local inspection for /etc/group files.
        |Use this after editing an etc/group file when you need an MCP-callable result instead of editor highlighting.
        |The tool reads one project-relative file path, defaults to "etc/group", rejects absolute paths and paths outside the project, and does not modify files.
        |Returns either a no-problems message or one line per duplicate using 1-based line and column positions.
        """
    )
    suspend fun inspect_etc_group_unique_names(
        @McpDescription(
            "Project-relative path to a file named 'group' whose parent directory is named 'etc'. Defaults to 'etc/group'."
        )
        file_path: String = DEFAULT_GROUP_PATH,
    ): String {
        val project = currentCoroutineContext().project
        val basePath = project.basePath ?: mcpFail("Project '${project.name}' does not have a base path")
        val groupFile = resolveEtcGroupPath(basePath, file_path)
        val text = withContext(Dispatchers.IO) {
            if (!Files.isRegularFile(groupFile)) {
                mcpFail("File '$file_path' does not exist in project '${project.name}'")
            }
            Files.readString(groupFile)
        }
        val duplicates = EtcGroupDuplicateNameFinder.findDuplicates(text)

        if (duplicates.isEmpty()) {
            return "No duplicate group names found in $file_path."
        }

        return buildString {
            appendLine("Duplicate group names in $file_path:")
            for (duplicate in duplicates) {
                appendLine(
                    "${duplicate.line}:${duplicate.columnStart}-${duplicate.columnEnd}: " +
                        "Group name '${duplicate.name}' is not unique"
                )
            }
        }.trimEnd()
    }

    private fun resolveEtcGroupPath(basePath: String, filePath: String): Path {
        val trimmedFilePath = filePath.trim()
        if (trimmedFilePath.isEmpty()) {
            mcpFail("file_path must not be empty")
        }

        val requestedPath = Path.of(trimmedFilePath)
        if (requestedPath.isAbsolute) {
            mcpFail("file_path must be project-relative, got '$filePath'")
        }

        val normalizedRelativePath = requestedPath.normalize()
        if (
            normalizedRelativePath.fileName?.toString() != EtcGroupDuplicateNameFinder.GROUP_FILE_NAME ||
            normalizedRelativePath.parent?.fileName?.toString() != EtcGroupDuplicateNameFinder.ETC_DIRECTORY_NAME
        ) {
            mcpFail("file_path must point to a file named 'group' whose parent directory is named 'etc'")
        }

        val projectBase = Path.of(basePath).toAbsolutePath().normalize()
        val resolvedPath = projectBase.resolve(normalizedRelativePath).normalize()
        if (!resolvedPath.startsWith(projectBase)) {
            mcpFail("file_path must stay inside the project, got '$filePath'")
        }

        return resolvedPath
    }

    private companion object {
        const val DEFAULT_GROUP_PATH = "etc/group"
    }
}
