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
        Map<String, Integer> glued = [
            "cpu": 4,
            "ram": 16
        System.out.println(glued);

        // not folded: a map built from an existing entry array
        Map.Entry<String, Integer>[] prepared = new Map.Entry[0];
        Map<String, Integer> fromArray = Map.ofEntries(prepared);
        System.out.println(fromArray);
    }

    interface Config {
    }

    interface Options {
        Set<String> excluded();
    }

    static <T> T runTask(java.util.function.Supplier<T> task) {
        return task.get();
    }

    static String process(String key, Integer value, Config config, Set<String> excluded, int[] coefficients) {
        return key + value;
    }

    static void collect(
        List<Map.Entry<String, String>> results,
        Map.Entry<String, Integer> item,
        Config config,
        Options options,
        int[] coefficients
    ) {
        // not folded: an entry spanning several lines would read as `}:` with the value alone on the next line
        results.add(Map.entry(
            runTask(
                () -> process(item.getKey(), item.getValue(), config,
                    options.excluded(), coefficients)),
            item.getKey()));
    }
}
