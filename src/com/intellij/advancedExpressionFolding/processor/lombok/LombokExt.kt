package com.intellij.advancedExpressionFolding.processor.lombok

import com.intellij.advancedExpressionFolding.processor.*
import com.intellij.advancedExpressionFolding.processor.lombok.AnnotationExt.ClassLevelAnnotation
import com.intellij.advancedExpressionFolding.processor.lombok.LombokConstructorExt.foldArgsConstructor
import com.intellij.advancedExpressionFolding.processor.lombok.LombokConstructorExt.foldNoArgsConstructor
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFieldExt.applyFieldLevel
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFieldExt.createFieldMap
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFieldExt.fieldOptimizationsPerField
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFieldExt.foldData
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFieldExt.foldProperties
import com.intellij.advancedExpressionFolding.processor.lombok.LombokDelegateExt.foldDelegate
import com.intellij.advancedExpressionFolding.processor.lombok.LombokFoldingAnnotation.*
import com.intellij.advancedExpressionFolding.processor.lombok.LombokMethodExt.interfaceSupport
import com.intellij.advancedExpressionFolding.processor.lombok.LombokMethodExt.isFinder
import com.intellij.advancedExpressionFolding.processor.lombok.LombokStandardExceptionExt.foldStandardException
import com.intellij.advancedExpressionFolding.processor.lombok.LombokUtilityClassExt.foldUtilityClass
import com.intellij.advancedExpressionFolding.processor.lombok.MethodType.*
import com.intellij.advancedExpressionFolding.settings.State
import com.intellij.advancedExpressionFolding.settings.state.ILombokState
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiField
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiClassType

object LombokExt : ILombokState by State()() {

    fun PsiClass.addLombokSupport(): List<ClassLevelAnnotation> {
        if (isInterface) {
            return interfaceSupport() ?: emptyList()
        }
        // the outer class hides this builder whole, its own annotations would only leak into that fold
        if (lombokBuilder && LombokBuilderExt.isExactBuilder(this)) {
            return emptyList()
        }

        val classLevelAnnotations = mutableListOf<ClassLevelAnnotation>()
        val fieldLevelAnnotations = mutableListOf<FieldLevelAnnotation>()

        classLevelAnnotations += foldLog(this.fields)
        classLevelAnnotations += foldBuilder()
        val standardException = if (lombokStandardException) foldStandardException() else emptyList()
        classLevelAnnotations += standardException
        val constructors = this.constructors.filterNot { constructor ->
            constructor.isIgnored() || standardException.any { constructor in it.elementsToHide }
        }.toTypedArray()
        val utilityClass = if (lombokUtilityClass) foldUtilityClass() else null
        if (utilityClass != null) {
            classLevelAnnotations += utilityClass
        } else {
            classLevelAnnotations += foldNoArgsConstructor(constructors)
        }

        createFieldMap(this)?.let { fieldsMap ->
            classLevelAnnotations += foldArgsConstructor(constructors, fieldsMap.values)

            val methodTypeToMethodsMap = methodsNotStatic.groupBy {
                it.findMethodType()
            }
            classLevelAnnotations += foldProperties(methodTypeToMethodsMap, fieldsMap, fieldLevelAnnotations)
            classLevelAnnotations += foldData(methodTypeToMethodsMap, fieldsMap, fieldLevelAnnotations)
            if (lombokDelegate) {
                foldDelegate(methodTypeToMethodsMap, fieldsMap, fieldLevelAnnotations)
            }
        }
        classOptimizations(classLevelAnnotations)

        val fieldLevelMap: Map<PsiField, MutableList<FieldLevelAnnotation>> = fieldLevelAnnotations.groupBy {
            it.field
        }.mapValues {
            it.value.toMutableList()
        }

        applyFieldLevel(fieldOptimizationsPerField(fieldLevelMap))

        return classLevelAnnotations
    }

    private fun PsiClass.foldBuilder(): List<ClassLevelAnnotation> {
        return allInnerClasses.filter {
            it.name?.endsWith("Builder") == true
        }.mapNotNull {
            val namelessBuilder = it.name == "${name}Builder"
            val exactBuilderFactory = if (lombokBuilder) LombokBuilderExt.exactBuilderFactory(this, it) else null
            if (exactBuilderFactory != null) {
                val arguments = if (namelessBuilder || it.name == "Builder") emptyList() else listOfNotNull(it.name)
                ClassLevelAnnotation(LOMBOK_EXACT_BUILDER, listOf(exactBuilderFactory, it), arguments = arguments)
            } else if (namelessBuilder) {
                ClassLevelAnnotation(LOMBOK_BUILDER, emptyList())
            } else if (it.name != null){
                ClassLevelAnnotation(LOMBOK_BUILDER, emptyList(), arguments = listOf(it.name!!))
            } else {
                null
            }
        }
    }

    private val LOGGER_ANNOTATIONS = mapOf(
        "java.util.logging.Logger" to LOMBOK_LOG,
        "org.slf4j.Logger" to LOMBOK_SLF4J,
        "org.slf4j.ext.XLogger" to LOMBOK_XSLF4J,
        "org.apache.log4j.Logger" to LOMBOK_LOG4J,
        "org.apache.logging.log4j.Logger" to LOMBOK_LOG4J2,
        "org.apache.commons.logging.Log" to LOMBOK_COMMONS_LOG,
        "org.jboss.logging.Logger" to LOMBOK_JBOSS_LOG,
        "com.google.common.flogger.FluentLogger" to LOMBOK_FLOGGER,
    )

    /**
     * The logger field of a known framework folds to that framework's Lombok annotation.
     * Lombok names the field `log`; another name is shown as the plugin's own `name = ...` argument.
     */
    private fun foldLog(
        fields: Array<PsiField>
    ): List<ClassLevelAnnotation> {
        return fields.mapNotNull { logField ->
            val annotation = (logField.type as? PsiClassType)?.resolve()?.qualifiedName
                ?.let(LOGGER_ANNOTATIONS::get) ?: return@mapNotNull null
            logField.markIgnored()
            val arguments = listOfNotNull(logField.name.takeIf { it != "log" }?.let { "name = $it" })
            ClassLevelAnnotation(annotation, listOf(logField), arguments = arguments)
        }
    }

    private fun classOptimizations(allAnnotations: MutableList<ClassLevelAnnotation>) {
        val annotations = allAnnotations.groupBy {
            it.classAnnotation
        }

        val usedAnnotations = annotations.keys.toMutableSet()
        LombokFoldingAnnotation.entries.forEach { groupingAnnotation ->
            groupingAnnotation.children()?.let { neededKids ->
                if (usedAnnotations.containsAll(neededKids)) {
                    if (groupingAnnotation == LOMBOK_DATA || groupingAnnotation == LOMBOK_VALUE) {
                        neededKids.add(LOMBOK_TO_STRING)
                    }
                    val hidingAnnotations = neededKids.mapNotNull {
                        annotations[it]
                    }.flatten()

                    val pure = hidingAnnotations.all {
                        it.pure
                    }

                    allAnnotations.removeAll {
                        it.classAnnotation in neededKids
                    }
                    usedAnnotations.removeAll(neededKids)

                    val elementsToHide = hidingAnnotations.flatMap(ClassLevelAnnotation::elementsToHide)
                    allAnnotations.add(ClassLevelAnnotation(groupingAnnotation, elementsToHide, pure))
                }
            }
        }
    }

    fun PsiMethod.findMethodType(): MethodType =
        when {
            isGetter() -> GETTER
            isWith() -> WITH
            isSetter() -> SETTER
            isToString() -> TO_STRING
            isEquals() -> EQUALS
            isHashCode() -> HASHCODE
            isFinder() -> FIND_BY
            else -> OTHER
        }
}
