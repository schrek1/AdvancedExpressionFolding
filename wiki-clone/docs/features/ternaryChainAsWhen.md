# Nested Ternary Chain as When (State field: ternaryChainAsWhen)

### Nested ternary chain as when
Shows a ternary chain (`c1 ? a : c2 ? b : d`) written with one branch per line as a subject-less Kotlin `when`: `when { c1 -> a`, `c2 -> b`, `else -> d }`. Only ` ? `, the `:` and the `;` are folded; conditions and values stay real code in source order. Applies to a `return`, a declaration or an assignment; a chain on one line, a ternary in an argument or a single ternary keeps the if-else fold.

#### Example: TernaryChainWhenTestData

```java
return device == null ? "none"
    : device.platform() == null ? device.name()
    : device.name() + " on " + device.platform();
```

In the editor, with the option on:
```java
return when {
    device == null -> "none"
    device.platform() == null -> device.name()
    else -> device.name() + " on " + device.platform()
}
```

`when {` and the closing `}` are virtual lines drawn by the editor; `return ` is folded and redrawn in front of
`when`. The branches are indented the same way. The document is unchanged.

Default: On
Controlled by: `ternaryChainAsWhen`
Related features: `conditionalAsIfElse`, `guardReturnWhen`
