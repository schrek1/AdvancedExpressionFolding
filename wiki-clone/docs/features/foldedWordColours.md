# Folded Words in Editor Colours (State field: foldedWordColours)

### Draw folded const, is, in, else, it, repeat, step... in their editor colours
A fold placeholder that is exactly one Kotlin word is drawn in the colour the editor scheme gives that word in real
Kotlin code, instead of the grey of folded text. The text is unchanged; the editor takes the colour from a highlighter
over the folded region, which exists only while the fold is collapsed.

| Word | Scheme key |
|---|---|
| `const`, `is`, `!is`, `in`, `!in`, `if`, `else`, `when`, `for`, `null`, `this`, `object`, `by`, `throw`, `return` | `JAVA_KEYWORD` |
| `repeat`, `let`, `with`, `run`, `apply`, `also`, `lazy` | `KOTLIN_EXTENSION_FUNCTION_CALL` when the scheme gives it a colour, else the function-call key |
| `step`, `downTo`, `until` | `CUSTOM_KOTLIN_INFIX_FUN` (plugin "Kotlin Additional Highlighting") when the scheme defines it, else as the function words |
| `it` | `KOTLIN_CLOSURE_DEFAULT_PARAMETER` when the scheme gives it a colour, else the parameter key |
| `@Getter`, `@Constructor(private)`, `@Size(max = 20)`, `@Getter @Setter` | `ANNOTATION_NAME_ATTRIBUTES` (`METADATA`), the colour of a real annotation |

A placeholder that is a run of annotations is one fold region and so one colour: the name and its arguments (`private` in
`@Constructor(private)`) are all in the annotation colour. A placeholder with more in it (`default const`, ` ?: throw `, `by lazy`, `?.let { return it }`) stays grey, and so does
`data`, which is also a property name. The scheme's bold or italic is not drawn: the editor takes only the colour of a
highlighter for a collapsed placeholder. The registry key `editor.highlight.foldings` must stay on (default).

#### Example: InOperatorTestData

examples/data/InOperatorTestData.java and folded/InOperatorTestData-folded.java: the `in` that replaces `>=` in
`age >= 18 && age <= 65` (shown as `age in 18..65`) is drawn in the keyword colour.

Default: On
Controlled by: `foldedWordColours`
Related features: `inOperator`, `varKeywordColour`
