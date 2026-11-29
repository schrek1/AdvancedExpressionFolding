# Kotlin Standard-Library Extensions (State field: kotlinStdlibExtensions)

### Java utility calls as Kotlin extensions (s.toInt(), s.lowercase())
Shows a Java utility call as the Kotlin standard-library extension that does exactly the same. Only the changed tokens fold; the operand stays real code.

| Java | Shown as |
|---|---|
| `Integer.parseInt(s)` | `s.toInt()` |
| `Long.parseLong(s)` | `s.toLong()` |
| `Double.parseDouble(s)` | `s.toDouble()` |
| `Float.parseFloat(s)` | `s.toFloat()` |
| `s.toLowerCase(Locale.ROOT)` | `s.lowercase()` |
| `s.toUpperCase(Locale.ROOT)` | `s.uppercase()` |

Only pairs with identical behaviour fold. These stay Java:

- `Integer.parseInt(s, radix)`: Kotlin's `toInt(radix)` rejects an invalid radix with another exception type.
- `s.toLowerCase()` and `toLowerCase(Locale.ENGLISH)` / `toLowerCase(locale)`: Kotlin's `lowercase()` is always `Locale.ROOT`, so a default-locale or other-locale call would change meaning.
- `String.valueOf(x)` as `x.toString()`: differs on `null`, and `valueOf` of a variable already folds through the existing `valueOf` handling.
- `s.substring(0, n)` / `s.substring(n)` as `take(n)` / `drop(n)`: `take` and `drop` clamp where `substring` throws.
- `list.get(0)` / `list.get(list.size() - 1)` as `first()` / `last()`: the exception type differs on an empty list.
- the null-safe forms (`x != null ? ... : null` as `x?.toInt()`): left to the Elvis / null-check folding.

A parse call whose argument is not a plain name, call, literal, element or parenthesised value (`Integer.parseInt(prefix + count)`) stays Java, because the argument would become the receiver of `.toInt()`.

#### Example: KotlinStdlibTestData

examples/data/KotlinStdlibTestData.java:
```java
        int parsedCount = Integer.parseInt(count);
        double parsedPrice = Double.parseDouble(price);
        String lower = name.toLowerCase(Locale.ROOT);
```

folded/KotlinStdlibTestData-folded.java:
```java
        int parsedCount = count.toInt();
        double parsedPrice = price.toDouble();
        String lower = name.lowercase();
```

Default: On
Controlled by: `kotlinStdlibExtensions`
