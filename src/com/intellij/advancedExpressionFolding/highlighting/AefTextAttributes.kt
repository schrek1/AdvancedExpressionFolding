package com.intellij.advancedExpressionFolding.highlighting

import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey

object AefTextAttributes {
    /// ISO text of a folded `X.parse("...")`; reads like the digits of a `LocalDate.of` literal, not like a string.
    val DATE_TIME_LITERAL: TextAttributesKey = TextAttributesKey.createTextAttributesKey(
        "ADVANCED_EXPRESSION_FOLDING_DATE_TIME_LITERAL",
        DefaultLanguageHighlighterColors.NUMBER,
    )
}
