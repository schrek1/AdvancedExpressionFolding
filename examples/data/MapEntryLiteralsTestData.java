package data;

import java.util.*;

import static java.util.Map.entry;

public class MapEntryLiteralsTestData {
    public static void main(String[] args) {
        Map.Entry<String, Integer> cpu = Map.entry("cpu", 4);
        System.out.println(cpu);
        Map<String, Integer> limits = Map.ofEntries(Map.entry("cpu", 4), Map.entry("ram", 16));
        System.out.println(limits);
        Map<String, Integer> single = Map.ofEntries(Map.entry("cpu", 4));
        System.out.println(single);
        Map<String, Integer> none = Map.ofEntries();
        System.out.println(none);
        Map<String, Integer> imported = Map.ofEntries(entry("cpu", 4), entry("ram", 16));
        System.out.println(imported);
        Map<String, Integer> computed = Map.ofEntries(Map.entry(args[0], args.length + 1));
        System.out.println(computed);
        Map<String, Integer> wrapped = Map.ofEntries(
            Map.entry("cpu", 4),
            Map.entry("ram", 16)
        );
        System.out.println(wrapped);

        // not folded: a map built from an existing entry array
        Map.Entry<String, Integer>[] prepared = new Map.Entry[0];
        Map<String, Integer> fromArray = Map.ofEntries(prepared);
        System.out.println(fromArray);
    }
}
