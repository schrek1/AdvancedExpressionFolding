# Kotlin Math Functions (State field: kotlinMathFunctions)

### Math calls as Kotlin functions (maxOf, abs, a.pow(b))
Shows `java.lang.Math` calls as the Kotlin function that does the same. Only the call syntax is folded; the operands stay real code.

| Java | Shown as |
|---|---|
| `Math.max(a, b)` / `Math.min(a, b)` | `maxOf(a, b)` / `minOf(a, b)` |
| `Math.abs(x)` | `abs(x)` |
| `Math.sqrt(x)` | `sqrt(x)` |
| `Math.floor(x)` / `Math.ceil(x)` | `floor(x)` / `ceil(x)` |
| `Math.pow(a, b)` | `a.pow(b)` |
| `Math.round(x)` | `x.roundToLong()` (`roundToInt()` for a `float`) |

`Math.round` returns a `long` that rounds half up, which is `roundToLong()`; Kotlin's own `round(x)` returns a `Double` that rounds half to even, so it is not used.

A call folds only where Kotlin accepts the same types and returns the same type: both operands of `max` / `min` have one type, `sqrt`, `floor`, `ceil` and the base of `pow` are `double` (Kotlin has no `Int.pow` or `sqrt(Int)`, and `Float.pow` returns a `Float`), the exponent of `pow` is `int` or `double`. A base that is not a plain name, call, literal, array element or parenthesised value (`Math.pow(a + 1, 2)`) stays Java. `Math.random()` and the other `Math` methods are not touched here; the `arithmeticExpressions` option has its own (mathematical-symbol) style for them, and this option wins where both fold the same call.

#### Example: KotlinMathTestData

examples/data/KotlinMathTestData.java:
```java
        int larger = Math.max(first, second);
        double distance = Math.abs(price - rate);
        double squared = Math.pow(price, 2);
        long rounded = Math.round(price);
```

folded/KotlinMathTestData-folded.java:
```java
        int larger = maxOf(first, second);
        double distance = abs(price - rate);
        double squared = price.pow(2);
        long rounded = price.roundToLong();
```

Default: On
Controlled by: `kotlinMathFunctions`
Related features: `arithmeticExpressions`
