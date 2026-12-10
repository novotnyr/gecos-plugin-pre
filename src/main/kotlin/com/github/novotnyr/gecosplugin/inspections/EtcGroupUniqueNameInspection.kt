package com.github.novotnyr.gecosplugin.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiFile

class EtcGroupUniqueNameInspection : LocalInspectionTool() {
    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor =
        object : PsiElementVisitor() {
            override fun visitFile(file: PsiFile) {
                val virtualFile = file.virtualFile ?: return
                if (virtualFile.name != GROUP_FILE_NAME || virtualFile.parent?.name != ETC_DIRECTORY_NAME) return

                val groupNames = mutableSetOf<String>()
                val text = file.text
                var lineStart = 0
                while (lineStart < text.length) {
                    val newline = text.indexOf('\n', lineStart)
                    val lineEnd = if (newline == -1) text.length else newline
                    val line = text.substring(lineStart, lineEnd).removeSuffix("\r")
                    val separator = line.indexOf(':')
                    if (separator > 0) {
                        val groupName = line.substring(0, separator)
                        if (!groupNames.add(groupName)) {
                            holder.registerProblem(
                                file,
                                "Group name '$groupName' is not unique",
                                ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                                TextRange(lineStart, lineStart + separator)
                            )
                        }
                    }

                    if (newline == -1) break
                    lineStart = newline + 1
                }
            }
        }

    private companion object {
        const val GROUP_FILE_NAME = "group"
        const val ETC_DIRECTORY_NAME = "etc"
    }
}