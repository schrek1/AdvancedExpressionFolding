# Var/Val in Keyword Colour (State field: varKeywordColour)

### Draw var/val in the keyword colour, not the grey of folded text
The `val` / `var` that stands in for a folded declaration (`final String x` as `val x`, `String x` as `var x`) is drawn
in the keyword colour of the editor scheme, like Java's own `var`, instead of the grey of folded text. The text is
unchanged; the editor takes the placeholder's colour from a highlighter over the folded region, which exists only
while the fold is collapsed, so an expanded declaration keeps its normal colours. Click-to-expand, caret movement,
soft wrap and copy behave as for any fold.

The `return null` of a null guard folded as `x ?: return null` (quick return) is a fold of its own and is drawn the same
way, while `?:` stays grey. Only a placeholder made of words alone is coloured; one with punctuation stays grey.

The key `editor.highlight.foldings` of the IDE registry must stay on (it is on by default); with it off the
placeholder stays grey. Only the fold's text takes the colour: the declaration's font style (e.g. bold keywords) and
background are those of folded text.

#### Example: VarTestData

examples/data/VarTestData.java:
```java
        String string = "Hello, world";
        int count = 0;
```

folded/VarTestData-folded.java (the folded text is unchanged; `val` and `var` are drawn in the keyword colour):
```java
        val string = "Hello, world";
        var count = 0;
```

Default: On
Controlled by: `varKeywordColour`
Related features: `varExpressionsCollapse`
