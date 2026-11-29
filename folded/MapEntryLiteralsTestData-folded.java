package data;

import java.util.*;

import static java.util.Map.entry;

public class MapEntryLiteralsTestData {
    public static void main(String[] args) {
        Map.Entry<String, Integer> cpu = "cpu": 4;
        System.out.println(cpu);
        Map<String, Integer> limits = ["cpu": 4, "ram": 16];
        System.out.println(limits);
        Map<String, Integer> single = ["cpu": 4];
        System.out.println(single);
        Map<String, Integer> none = [:];
        System.out.println(none);
        Map<String, Integer> imported = ["cpu": 4, "ram": 16];
        System.out.println(imported);
        Map<String, Integer> computed = [args[0]: args.length + 1];
        System.out.println(computed);
        Map<String, Integer> wrapped = [
            "cpu": 4,
            "ram": 16
        ];
        System.out.println(wrapped);

        // not folded: a map built from an existing entry array
        Map.Entry<String, Integer>[] prepared = new Map.Entry[0];
        Map<String, Integer> fromArray = Map.ofEntries(prepared);
        System.out.println(fromArray);
    }
}
