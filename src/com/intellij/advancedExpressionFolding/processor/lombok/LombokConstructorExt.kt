package com.intellij.advancedExpressionFolding.processor.lombok

import com.intellij.advancedExpressionFolding.processor.*
import com.intellij.advancedExpressionFolding.processor.core.BaseExtension
import com.intellij.advancedExpressionFolding.processor.lombok.AnnotationExt.ClassLevelAnnotation
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFoldingAnnotation.*
import com.intellij.psi.PsiField
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiParameter

object LombokConstructorExt : BaseExtension() {
    fun foldNoArgsConstructor(constructors: Array<PsiMethod>): List<ClassLevelAnnotation> {
        return constructors.firstOrNull {
            isNoArgsConstructor(it) && it.body?.hasComments() != true
        }?.let {
            listOf(ClassLevelAnnotation(LOMBOK_NO_ARGS_CONSTRUCTOR, listOf(it), arguments = it.modifierAsArgument()))
        } ?: emptyList()
    }

    fun foldArgsConstructor(
        constructors: Array<PsiMethod>,
        fields: Collection<PsiField>,
    ): List<ClassLevelAnnotation> = constructors.mapNotNull { constructor ->
        constructor.foldArgsConstructor(fields)
    }

    /**
     * Lombok generates only the constructors of `@AllArgsConstructor` (every field) and `@RequiredArgsConstructor`
     * (the final fields without initializer), both with one parameter per field in declaration order.
     * Any other constructor stays visible code.
     */
    private fun PsiMethod.foldArgsConstructor(fields: Collection<PsiField>): ClassLevelAnnotation? {
        val taken = takenFields(fields) ?: return null
        val annotation = when {
            taken == fields.toList() && fields.all { it.isFinal() } -> LOMBOK_REQUIRED_ARGS_CONSTRUCTOR
            taken == fields.toList() -> LOMBOK_ALL_ARGS_CONSTRUCTOR
            taken == requiredFields(fields) -> LOMBOK_REQUIRED_ARGS_CONSTRUCTOR
            else -> return null
        }
        return ClassLevelAnnotation(annotation, listOf(this), arguments = modifierAsArgument())
    }

    private fun requiredFields(fields: Collection<PsiField>) =
        fields.filter { it.isFinal() && !it.hasInitializer() }.takeIf { it.isNotEmpty() }

    /** The fields the constructor assigns, in parameter order; `null` unless its body only assigns its parameters. */
    private fun PsiMethod.takenFields(fields: Collection<PsiField>): List<PsiField>? {
        if (!hasParamsAndFields(fields)) return null
        val paramToFieldMap: Map<PsiParameter, PsiField> = MethodBodyInspector.createParameterFieldMap(this, fields)
            ?: return null
        return parameterList.parameters.map { paramToFieldMap[it] ?: return null }
    }

    fun isNoArgsConstructor(method: PsiMethod) = !method.hasParameters() && MethodBodyInspector.isPureNoArgsConstructor(method)

    fun PsiMethod.hasParamsAndFields(fields: Collection<PsiField>) = hasParameters() && fields.isNotEmpty()

    /** Lombok spells the package-private access `AccessLevel.PACKAGE`, not `default`. */
    fun PsiMethod.modifierAsArgument(): List<String> {
        val modifier = this.modifier()
        return when {
            modifier.isPublic() -> emptyList()
            modifier.isDefault() -> listOf("package")
            else -> listOf(modifier.modifier)
        }
    }
}
