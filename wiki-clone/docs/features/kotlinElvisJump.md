# Null Guard as Elvis Jump (State field: kotlinElvisJump)

### Null Guard as Elvis Jump
Shows a null guard whose whole body is one jump as Kotlin's Elvis with that jump. The declaration and its guard end up on one line; the code order stays as written. Only the line break, `if (order == null)` and the `;` are folded, the jump (`return`, `throw ...`, `continue`, `break`) keeps its own tokens.

A guard with nothing declared right above it shows as `order ?: return`.

#### Example: NullCheckJumpTestData

examples/data/NullCheckJumpTestData.java:
```java
        Order order = repository.find(id);
        if (order == null) {
            return;
        }
// ...
        Order order = repository.find(id);
        if (order == null) {
            throw new NotFoundException(id);
        }
```

folded/NullCheckJumpTestData-folded.java:
```java
        val order = repository.find(id) ?: return
// ...
        val order = repository.find(id) ?: throw new NotFoundException(id)
```

Stays as written: an extra statement in the body, an `else` branch, a comment inside the `if`, a longer condition (`order == null || id < 0`), a `return` inside a lambda and a `break` that leaves a `switch`.

How it meets other folds:
- `return null` after a method call stays with `kotlinQuickReturn` (`?: return null`); the same guard after a field read or an array element is folded here.
- A throw of `IllegalStateException("message")` after a declaration shows as `?: error("message")` with `kotlinPreconditions` on. A guard with nothing declared above it that throws `IllegalArgumentException` or `IllegalStateException` is left to `kotlinPreconditions` (`require` / `check`).
- Replaces the one-line guard of `guardIfOneLiner` and `guardReturnWhen` for a null check; those keep every other guard.

Default: On
Controlled by: `kotlinElvisJump`
Related features: `kotlinQuickReturn`, `kotlinPreconditions`, `guardIfOneLiner`, `guardReturnWhen`
