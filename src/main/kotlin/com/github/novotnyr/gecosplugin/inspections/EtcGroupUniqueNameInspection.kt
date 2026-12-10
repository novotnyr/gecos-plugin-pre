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
                if (
                    virtualFile.name != EtcGroupDuplicateNameFinder.GROUP_FILE_NAME ||
                    virtualFile.parent?.name != EtcGroupDuplicateNameFinder.ETC_DIRECTORY_NAME
                ) {
                    return
                }

                for (duplicate in EtcGroupDuplicateNameFinder.findDuplicates(file.text)) {
                    holder.registerProblem(
                        file,
                        "Group name '${duplicate.name}' is not unique",
                        ProblemHighlightType.GENERIC_ERROR_OR_WARNING,
                        TextRange(duplicate.textRangeStart, duplicate.textRangeEnd)
                    )
                }
            }
        }
}
