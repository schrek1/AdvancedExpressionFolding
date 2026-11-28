package data;

import <fold text='...' expand='false'>java.util.*;

import static java.util.Map.entry;</fold>

public class MapEntryLiteralsTestData {
    public static void main(String[] args) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Map.Entry<String, Integer></fold> cpu = <fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(cpu);
        <fold text='val' expand='false'>Map<String, Integer></fold> limits = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>, <fold text='' expand='false'>Map.entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(limits);
        <fold text='val' expand='false'>Map<String, Integer></fold> single = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(single);
        <fold text='val' expand='false'>Map<String, Integer></fold> none = <fold text='[:]' expand='false'>Map.ofEntries()</fold>;
        <fold text='' expand='false'>System.out.</fold>println(none);
        <fold text='val' expand='false'>Map<String, Integer></fold> imported = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>, <fold text='' expand='false'>entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(imported);
        <fold text='val' expand='false'>Map<String, Integer></fold> computed = <fold text='[' expand='false'>Map.ofEntries(</fold><fold text='' expand='false'>Map.entry(</fold>args[0]<fold text=':' expand='false'>,</fold> args.length + 1<fold text='' expand='false'>)</fold><fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(computed);
        <fold text='val' expand='false'>Map<String, Integer></fold> wrapped = <fold text='[' expand='false'>Map.ofEntries(</fold>
            <fold text='' expand='false'>Map.entry(</fold>"cpu"<fold text=':' expand='false'>,</fold> 4<fold text='' expand='false'>)</fold>,
            <fold text='' expand='false'>Map.entry(</fold>"ram"<fold text=':' expand='false'>,</fold> 16<fold text='' expand='false'>)</fold>
        <fold text=']' expand='false'>)</fold>;
        <fold text='' expand='false'>System.out.</fold>println(wrapped);

        // not folded: a map built from an existing entry array
        <fold text='val' expand='false'>Map.Entry<String, Integer>[]</fold> prepared = new Map.Entry[0];
        <fold text='val' expand='false'>Map<String, Integer></fold> fromArray = Map.ofEntries(prepared);
        <fold text='' expand='false'>System.out.</fold>println(fromArray);
    }</fold>
}
