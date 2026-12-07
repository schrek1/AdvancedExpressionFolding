package data;

import java.util.*;

public class MapAndEmptyCollectionLiteralsTestData {
    static final Map<String, String> PARAMS = [
        "amount": "1250 USDC",
        "rate": "1 USDC ~ 1 USDC",
        "entity": "SHOP_LTD"

    static final Map<String, Integer> LIMITS = [
        "cpu": 4,
        "ram": 16
    ];

    static final List<String> CURRENCIES = [
        "USDC",
        "USDT",
        "EURC"

    static void fillBody(Map<String, Object> body, Map<String, List<String>> groups) {
        body["additionalData"] = [
            "activationId": "ACT-1",
            "ipAddress": "203.0.113.10",
            "authFactor": "PUSH"
        body["limits"] = [
            "cpu": 4,
            "ram": 16
        ];
        groups["currencies"] = [
            "USDC",
            "USDT"
    }

    public static void main(String[] args) {
        Map<String, Integer> limits = ["cpu": 4, "ram": 16];
        System.out.println(limits);
        Map<String, Integer> single = ["cpu": 4];
        System.out.println(single);
        Map<String, Integer> emptyMap = [:];
        System.out.println(emptyMap);
        Map<String, Long> counts = [:];
        System.out.println(counts);
        Map<String, Long> emptyCounts = [:];
        System.out.println(emptyCounts);
        Map<String, Long> sorted = [:];
        System.out.println(sorted);

        List<String> names = [];
        System.out.println(names);
        List<String> tags = [];
        System.out.println(tags);
        List<String> noTags = [];
        System.out.println(noTags);
        Set<String> ids = [];
        System.out.println(ids);
        Set<String> seen = [];
        System.out.println(seen);
        Set<String> noIds = [];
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
