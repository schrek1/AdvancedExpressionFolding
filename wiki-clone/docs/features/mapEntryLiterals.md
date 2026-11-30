# Map Entries (State field: mapEntryLiterals)

### Map entries: Map.entry(k, v) as k: v, Map.ofEntries(...) as [k: v]
Shows a map entry the way the map literal of `mapAndEmptyCollectionLiterals` shows a pair, so `Map.ofEntries(...)`
reads exactly like `Map.of(...)`.

#### Example: MapEntryLiteralsTestData

examples/data/MapEntryLiteralsTestData.java:
```java
        Map.Entry<String, Integer> cpu = Map.entry("cpu", 4);
        Map<String, Integer> limits = Map.ofEntries(Map.entry("cpu", 4), Map.entry("ram", 16));
        Map<String, Integer> none = Map.ofEntries();
```

folded/MapEntryLiteralsTestData-folded.java:
```java
        Map.Entry<String, Integer> cpu = "cpu": 4;
        Map<String, Integer> limits = ["cpu": 4, "ram": 16];
        Map<String, Integer> none = [:];
```

Folds:
- `Map.entry(k, v)` → `k: v` (also `entry(k, v)` after `import static java.util.Map.entry`)
- `Map.ofEntries(entry, ...)` → `[k1: v1, ...]` when every argument is a `Map.entry` call; `Map.ofEntries()` → `[:]`

Only `Map.entry(`, the comma and the closing parenthesis fold; key and value stay real code. A `Map.ofEntries`
over an array or a variable stays as written.
A `Map.entry(...)` call that spans several lines stays as written too, so the key never ends in `}:` with
the value alone on the next line.

Default: On
Controlled by: `mapEntryLiterals`
Related features: `mapAndEmptyCollectionLiterals`
