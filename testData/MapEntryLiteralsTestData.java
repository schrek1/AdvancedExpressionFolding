package data;

import <fold text='...' expand='false'>java.util.*;

import static java.util.Map.entry;</fold>

public class MapEntryLiteralsTestData {
    public static void main(String[] args) <fold text='{...}' expand='true'>{
        Map.Entry<String, Integer> cpu = <fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>;
        System.out.println(cpu);
        Map<String, Integer> limits = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>, <fold text='' expand='false'>Map.entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        System.out.println(limits);
        Map<String, Integer> single = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        System.out.println(single);
        Map<String, Integer> none = <fold text='[:]' expand='false'>Map.ofEntries()</fold>;
        System.out.println(none);
        Map<String, Integer> imported = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>, <fold text='' expand='false'>entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        System.out.println(imported);
        Map<String, Integer> computed = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>args[0]<fold text=':' expand='false'>,</fold> args.length + 1<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        System.out.println(computed);
        Map<String, Integer> wrapped = <fold text='[' expand='false'>Map.ofEntries(</fold>
            <fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>,
            <fold text='' expand='false'>Map.entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold>
        <fold text=']' expand='false'>)</fold>;
        System.out.println(wrapped);
        Map<String, Integer> glued = <fold text='[' expand='false'>Map.ofEntries(</fold>
            <fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>,
            <fold text='' expand='false'>Map.entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold><fold text='' expand='false'>);</fold>
        System.out.println(glued);

        // not folded: a map built from an existing entry array
        Map.Entry<String, Integer>[] prepared = new Map.Entry[0];
        Map<String, Integer> fromArray = Map.ofEntries(prepared);
        System.out.println(fromArray);
    }</fold>

    interface Config <fold text='{...}' expand='true'>{
    }</fold>

    interface Options <fold text='{...}' expand='true'>{
        Set<String> excluded();
    }</fold>

    static <T> T runTask(java.util.function.Supplier<T> task)<fold text=' { ' expand='false'> {
        </fold>return task.get();<fold text=' }' expand='false'>
    }</fold>

    static String process(String key, Integer value, Config config, Set<String> excluded, int[] coefficients) <fold text='{...}' expand='true'>{
        return key + value;
    }</fold>

    static void collect(
        List<Map.Entry<String, String>> results,
        Map.Entry<String, Integer> item,
        Config config,
        Options options,
        int[] coefficients
    ) <fold text='{...}' expand='true'>{
        // not folded: an entry spanning several lines would read as `}:` with the value alone on the next line
        results.add(Map.entry(
            runTask(
                () -> process(item.getKey(), item.getValue(), config,
                    options.excluded(), coefficients)),
            item.getKey()));
    }</fold>
}
