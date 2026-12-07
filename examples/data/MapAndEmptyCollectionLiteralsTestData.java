package data;

import java.util.*;

public class MapAndEmptyCollectionLiteralsTestData {
    static final Map<String, String> PARAMS = Map.of(
        "amount", "1250 USDC",
        "rate", "1 USDC ~ 1 USDC",
        "entity", "SHOP_LTD");

    static final Map<String, Integer> LIMITS = Map.of(
        "cpu", 4,
        "ram", 16
    );

    static final List<String> CURRENCIES = List.of(
        "USDC",
        "USDT",
        "EURC");

    static void fillBody(Map<String, Object> body, Map<String, List<String>> groups) {
        body.put("additionalData", Map.of(
            "activationId", "ACT-1",
            "ipAddress", "203.0.113.10",
            "authFactor", "PUSH"));
        body.put("limits", Map.of(
            "cpu", 4,
            "ram", 16
        ));
        groups.put("currencies", List.of(
            "USDC",
            "USDT"));
    }

    public static void main(String[] args) {
        Map<String, Integer> limits = Map.of("cpu", 4, "ram", 16);
        System.out.println(limits);
        Map<String, Integer> single = Map.of("cpu", 4);
        System.out.println(single);
        Map<String, Integer> emptyMap = Map.of();
        System.out.println(emptyMap);
        Map<String, Long> counts = new HashMap<>();
        System.out.println(counts);
        Map<String, Long> emptyCounts = Collections.emptyMap();
        System.out.println(emptyCounts);
        Map<String, Long> sorted = new TreeMap<>();
        System.out.println(sorted);

        List<String> names = List.of();
        System.out.println(names);
        List<String> tags = new ArrayList<>();
        System.out.println(tags);
        List<String> noTags = Collections.emptyList();
        System.out.println(noTags);
        Set<String> ids = Set.of();
        System.out.println(ids);
        Set<String> seen = new HashSet<>();
        System.out.println(seen);
        Set<String> noIds = Collections.emptySet();
        System.out.println(noIds);

        // not folded: arguments, double-brace subclasses and other map factories
        Map<String, Long> copy = new HashMap<>(counts);
        System.out.println(copy);
        Map<String, Integer> filled = new HashMap<>() {
            {
                put("cpu", 4);
            }
        };
        System.out.println(filled);
    }
}
