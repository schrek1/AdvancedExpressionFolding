# Stream collect(toMap) as associateBy / associate (State field: streamAssociate)

### Stream collect(toMap) as Kotlin's associateBy / associate
Shows `collect(toMap(...))` as Kotlin's `associateBy`, `associate` or `associateWith`, when the key and the value are a
getter / record accessor reference or `identity()` / `x -> x`. `.stream()` directly on a collection is folded away.

Default: On
Controlled by: `streamAssociate`
Related features: `streamSpreadChain` (drops `.stream()` the same way)

---

#### Detailed Folding Reference

| Java | Folded |
|---|---|
| `toMap(Order::getId, identity())` | `associateBy { it.id }` |
| `toMap(Order::getId, Order::getAmount)` | `associate { it.id to it.amount }` |
| `toMap(identity(), Order::getAmount)` | `associateWith { it.amount }` |
| merge `(first, second) -> second` | as without a merge: Kotlin keeps the last |
| merge `(first, _) -> first` | `distinctBy { it.id }.associateBy { it.id }` |
| any other merge, a map supplier, a lambda key or value | unfolded |

Without a merge function Java throws on a duplicate key while Kotlin keeps the last; the fold shows both as `associateBy`.

examples/data/StreamAssociateTestData.java:
```java
        Map<String, Order> byId = orders.stream().collect(toMap(Order::getId, identity()));
        Map<String, Order> firstById = orders.stream().collect(toMap(Order::getId, identity(), (first, _) -> first));
        Map<String, BigDecimal> amountById = orders.stream().collect(Collectors.toMap(Order::getId, Order::getAmount));
```
folded/StreamAssociateTestData-folded.java:
```java
        Map<String, Order> byId = orders.associateBy { it.id };
        Map<String, Order> firstById = orders.distinctBy { it.id }.associateBy { it.id };
        Map<String, BigDecimal> amountById = orders.associate { it.id to it.amount };
```
