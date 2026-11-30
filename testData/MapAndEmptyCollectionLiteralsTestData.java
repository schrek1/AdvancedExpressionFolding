package data;

import java.util.*;

public class MapAndEmptyCollectionLiteralsTestData {
    static final Map<String, String> PARAMS = <fold text='[' expand='false'>Map.of(</fold>
        "amount"<fold text=':' expand='false'>,</fold> "1250 USDC",
        "rate"<fold text=':' expand='false'>,</fold> "1 USDC ~ 1 USDC",
        "entity"<fold text=':' expand='false'>,</fold> "SHOP_LTD"<fold text='' expand='false'>);</fold>

    static final Map<String, Integer> LIMITS = <fold text='[' expand='false'>Map.of(</fold>
        "cpu"<fold text=':' expand='false'>,</fold> 4,
        "ram"<fold text=':' expand='false'>,</fold> 16
    <fold text=']' expand='false'>)</fold>;

    static final List<String> CURRENCIES = <fold text='[' expand='false'>List.of(</fold>
        "USDC",
        "USDT",
        "EURC"<fold text='' expand='false'>);</fold>

    public static void main(String[] args) <fold text='{...}' expand='true'>{
        Map<String, Integer> limits = <fold text='[' expand='false'>Map.of(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4, "ram"<fold text=':' expand='false'>,</fold> 16<fold text=']' expand='false'>)</fold>;
        System.out.println(limits);
        Map<String, Integer> single = <fold text='[' expand='false'>Map.of(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text=']' expand='false'>)</fold>;
        System.out.println(single);
        Map<String, Integer> emptyMap = <fold text='[:]' expand='false'>Map.of()</fold>;
        System.out.println(emptyMap);
        Map<String, Long> counts = <fold text='[:]' expand='false'>new HashMap<>()</fold>;
        System.out.println(counts);
        Map<String, Long> emptyCounts = <fold text='[:]' expand='false'>Collections.emptyMap()</fold>;
        System.out.println(emptyCounts);
        Map<String, Long> sorted = <fold text='[:]' expand='false'>new TreeMap<>()</fold>;
        System.out.println(sorted);

        List<String> names = <fold text='[]' expand='false'>List.of()</fold>;
        System.out.println(names);
        List<String> tags = <fold text='[]' expand='false'>new ArrayList<>()</fold>;
        System.out.println(tags);
        List<String> noTags = <fold text='[]' expand='false'>Collections.emptyList()</fold>;
        System.out.println(noTags);
        Set<String> ids = <fold text='[]' expand='false'>Set.of()</fold>;
        System.out.println(ids);
        Set<String> seen = <fold text='[]' expand='false'>new HashSet<>()</fold>;
        System.out.println(seen);
        Set<String> noIds = <fold text='[]' expand='false'>Collections.emptySet()</fold>;
        System.out.println(noIds);

        // not folded: arguments, double-brace subclasses and other map factories
        Map<String, Long> copy = new HashMap<>(counts);
        System.out.println(copy);
        Map<String, Integer> filled = new HashMap<>() <fold text='{...}' expand='true'>{
            <fold text='{...}' expand='true'>{
                put("cpu", 4);
            }</fold>
        }</fold>;
        System.out.println(filled);
    }</fold>
}
