package com.intellij.advancedExpressionFolding.highlighting

import com.intellij.lang.java.JavaLanguage
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import javax.swing.Icon

class AefColorSettingsPage : ColorSettingsPage {
    override fun getDisplayName() = "Advanced Expression Folding"

    override fun getIcon(): Icon? = null

    override fun getAttributeDescriptors() = arrayOf(
        AttributesDescriptor("Date/time literal", AefTextAttributes.DATE_TIME_LITERAL),
    )

    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY

    override fun getHighlighter(): SyntaxHighlighter =
        SyntaxHighlighterFactory.getSyntaxHighlighter(JavaLanguage.INSTANCE, null, null)

    override fun getDemoText() = """
        OffsetDateTime createdAt = OffsetDateTime.parse("<dt>2023-10-01T15:38:22Z</dt>");
        LocalDate birthday = LocalDate.parse("<dt>2020-07-10</dt>");
        Duration timeout = Duration.parse("<dt>PT1H30M</dt>");
    """.trimIndent()

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey> =
        mapOf("dt" to AefTextAttributes.DATE_TIME_LITERAL)
}
