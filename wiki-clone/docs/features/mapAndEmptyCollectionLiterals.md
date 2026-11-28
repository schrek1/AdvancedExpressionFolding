# Map Literals and Empty Collections (State field: mapAndEmptyCollectionLiterals)

### Map literals and empty collections: ["key": value], [], [:]
Shows map factories and empty collections in the bracket style the plugin already uses for list literals, as in
Groovy and Swift.

#### Example: MapAndEmptyCollectionLiteralsTestData

examples/data/MapAndEmptyCollectionLiteralsTestData.java:
```java
        Map<String, Integer> limits = Map.of("cpu", 4, "ram", 16);
        Map<String, Long> counts = new HashMap<>();
        List<String> names = List.of();
        Set<String> noIds = Collections.emptySet();
```

folded/MapAndEmptyCollectionLiteralsTestData-folded.java:
```java
        Map<String, Integer> limits = ["cpu": 4, "ram": 16];
        Map<String, Long> counts = [:];
        List<String> names = [];
        Set<String> noIds = [];
```

Folds:
- `Map.of(k1, v1, ...)` → `[k1: v1, ...]`
- `List.of(a, b)` and `Set.of(a, b)` → `[a, b]` (a set reads like a list); `Set.of(array)` → `[*array]`
- `[:]`: `Map.of()`, `Collections.emptyMap()`, `new HashMap<>()`, `new LinkedHashMap<>()`, `new TreeMap<>()`,
  `new ConcurrentHashMap<>()`, `new EnumMap<>(Key.class)` and the other map implementations, Guava
  `Maps.newHashMap()`, `Maps.newLinkedHashMap()`, ...
- `[]`: `List.of()`, `Set.of()`, `Collections.emptyList()`, `Collections.emptySet()`, `new ArrayList<>()`,
  `new HashSet<>()`, `new LinkedHashSet<>()`, `new TreeSet<>()`, `new LinkedList<>()`,
  `new CopyOnWriteArrayList<>()`, `new ArrayDeque<>()` and the like, Guava `Lists.newArrayList()`,
  `Sets.newHashSet()`, ...

Stays as written: constructors and factories with arguments (`new HashMap<>(other)`, `new TreeMap<>(comparator)`,
`new LinkedHashMap<>(16)`, `Lists.newArrayList(a, b)`), double-brace subclasses (`new HashMap<>() {{ ... }}`) and
`Map.ofEntries(...)`.

Default: On
Controlled by: `mapAndEmptyCollectionLiterals`
Related features: `getExpressionsCollapse`
