package data;

import java.util.*;

public class MapAndEmptyCollectionLiteralsTestData {
    <fold text='const' expand='false'>static final</fold> Map<String, String> PARAMS = <fold text='[' expand='false'>Map.of(</fold>
        "amount"<fold text=':' expand='false'>,</fold> "1250 USDC",
        "rate"<fold text=':' expand='false'>,</fold> "1 USDC ~ 1 USDC",
        "entity"<fold text=':' expand='false'>,</fold> "SHOP_LTD"<fold text='' expand='false'>);</fold>

    <fold text='const' expand='false'>static final</fold> Map<String, Integer> LIMITS = <fold text='[' expand='false'>Map.of(</fold>
        "cpu"<fold text=':' expand='false'>,</fold> 4,
        "ram"<fold text=':' expand='false'>,</fold> 16
    <fold text=']' expand='false'>)</fold>;

    <fold text='const' expand='false'>static final</fold> List<String> CURRENCIES = <fold text='[' expand='false'>List.of(</fold>
        "USDC",
        "USDT",
        "EURC"<fold text='' expand='false'>);</fold>

    static void fillBody(Map<String, Object> body, Map<String, List<String>> groups) <fold text='{...}' expand='true'>{
        body<fold text='[' expand='false'>.put(</fold>"additionalData"<fold text='] = ' expand='false'>, </fold><fold text='[' expand='false'>Map.of(</fold>
            "activationId"<fold text=':' expand='false'>,</fold> "ACT-1",
            "ipAddress"<fold text=':' expand='false'>,</fold> "203.0.113.10",
            "authFactor"<fold text=':' expand='false'>,</fold> "PUSH"<fold text='' expand='false'>)</fold><fold text='' expand='false'>)</fold><fold text='' expand='false'>;</fold>
        body<fold text='[' expand='false'>.put(</fold>"limits"<fold text='] = ' expand='false'>, </fold><fold text='[' expand='false'>Map.of(</fold>
            "cpu"<fold text=':' expand='false'>,</fold> 4,
            "ram"<fold text=':' expand='false'>,</fold> 16
        <fold text=']' expand='false'>)</fold><fold text='' expand='false'>)</fold>;
        groups<fold text='[' expand='false'>.put(</fold>"currencies"<fold text='] = ' expand='false'>, </fold><fold text='[' expand='false'>List.of(</fold>
            "USDC",
            "USDT"<fold text='' expand='false'>)</fold><fold text='' expand='false'>)</fold><fold text='' expand='false'>;</fold>
    }</fold>

    public static void main(String[] args) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Map<String, Integer></fold> limits = <fold text='[' expand='false'>Map.of(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4, "ram"<fold text=':' expand='false'>,</fold> 16<fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(limits);
        <fold text='val' expand='false'>Map<String, Integer></fold> single = <fold text='[' expand='false'>Map.of(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(single);
        <fold text='val' expand='false'>Map<String, Integer></fold> emptyMap = <fold text='[:]' expand='false'>Map.of()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(emptyMap);
        <fold text='val' expand='false'>Map<String, Long></fold> counts = <fold text='[:]' expand='false'>new HashMap<>()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(counts);
        <fold text='val' expand='false'>Map<String, Long></fold> emptyCounts = <fold text='[:]' expand='false'>Collections.emptyMap()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(emptyCounts);
        <fold text='val' expand='false'>Map<String, Long></fold> sorted = <fold text='[:]' expand='false'>new TreeMap<>()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(sorted);

        <fold text='val' expand='false'>List<String></fold> names = <fold text='[]' expand='false'>List.of()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(names);
        <fold text='val' expand='false'>List<String></fold> tags = <fold text='[]' expand='false'>new ArrayList<>()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(tags);
        <fold text='val' expand='false'>List<String></fold> noTags = <fold text='[]' expand='false'>Collections.emptyList()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(noTags);
        <fold text='val' expand='false'>Set<String></fold> ids = <fold text='[]' expand='false'>Set.of()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(ids);
        <fold text='val' expand='false'>Set<String></fold> seen = <fold text='[]' expand='false'>new HashSet<>()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(seen);
        <fold text='val' expand='false'>Set<String></fold> noIds = <fold text='[]' expand='false'>Collections.emptySet()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(noIds);

        // not folded: arguments, double-brace subclasses and other map factories
        <fold text='val' expand='false'>Map<String, Long></fold> copy = <fold text='' expand='false'>new </fold>HashMap<>(counts);
        <fold text='' expand='false'>System.out.</fold>println(copy);
        <fold text='val' expand='false'>Map<String, Integer></fold> filled = new HashMap<>() <fold text='{...}' expand='true'>{
            <fold text='{...}' expand='true'>{
                put("cpu", 4);
            }</fold>
        }</fold>;
        <fold text='' expand='false'>System.out.</fold>println(filled);
    }</fold>
}
