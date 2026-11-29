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

        // not folded: a map built from an existing entry array
        Map.Entry<String, Integer>[] prepared = new Map.Entry[0];
        Map<String, Integer> fromArray = Map.ofEntries(prepared);
        System.out.println(fromArray);
    }</fold>
}
