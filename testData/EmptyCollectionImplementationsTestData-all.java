package data;

import <fold text='...' expand='false'>com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;</fold>

public class EmptyCollectionImplementationsTestData {
    enum Unit <fold text='{...}' expand='true'>{ SECOND, MINUTE }</fold>

    public static void main(String[] args) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>Map<String, Long></fold> ordered = <fold text='[:]' expand='false'>new LinkedHashMap<>()</fold>;
        <fold text='val' expand='false'>Map<String, Long></fold> sorted = <fold text='[:]' expand='false'>new TreeMap<>()</fold>;
        <fold text='val' expand='false'>Map<String, Long></fold> shared = <fold text='[:]' expand='false'>new ConcurrentHashMap<>()</fold>;
        <fold text='val' expand='false'>Map<Unit, Long></fold> perUnit = <fold text='[:]' expand='false'>new EnumMap<>(Unit.class)</fold>;
        <fold text='val' expand='false'>Set<String></fold> orderedIds = <fold text='[]' expand='false'>new LinkedHashSet<>()</fold>;
        <fold text='val' expand='false'>Set<String></fold> sortedIds = <fold text='[]' expand='false'>new TreeSet<>()</fold>;
        <fold text='val' expand='false'>List<String></fold> chain = <fold text='[]' expand='false'>new LinkedList<>()</fold>;
        <fold text='val' expand='false'>List<String></fold> snapshot = <fold text='[]' expand='false'>new CopyOnWriteArrayList<>()</fold>;
        <fold text='val' expand='false'>Deque<String></fold> pending = <fold text='[]' expand='false'>new ArrayDeque<>()</fold>;

        <fold text='val' expand='false'>List<String></fold> guavaList = <fold text='[]' expand='false'>Lists.newArrayList()</fold>;
        <fold text='val' expand='false'>Set<String></fold> guavaSet = <fold text='[]' expand='false'>Sets.newHashSet()</fold>;
        <fold text='val' expand='false'>Map<String, Long></fold> guavaMap = <fold text='[:]' expand='false'>Maps.newHashMap()</fold>;
        <fold text='val' expand='false'>Map<String, Long></fold> guavaOrdered = <fold text='[:]' expand='false'>Maps.newLinkedHashMap()</fold>;

        <fold text='val' expand='false'>Set<String></fold> ids = <fold text='[' expand='false'>Set.of(</fold>"a", "b"<fold text=']' expand='false'>)</fold>;
        <fold text='val' expand='false'>Set<String></fold> idsFromArray = <fold text='[*' expand='false'>Set.of(</fold>args<fold text=']' expand='false'>)</fold>;

        // not folded: constructors and factories that carry configuration or content
        <fold text='val' expand='false'>Map<String, Long></fold> reversed = <fold text='' expand='false'>new </fold>TreeMap<>(Comparator.reverseOrder());
        <fold text='val' expand='false'>Map<String, Long></fold> sized = <fold text='' expand='false'>new </fold>LinkedHashMap<>(16);
        <fold text='val' expand='false'>Map<Unit, Long></fold> perUnitCopy = <fold text='' expand='false'>new </fold>EnumMap<>(perUnit);
        <fold text='val' expand='false'>List<String></fold> copied = <fold text='' expand='false'>new </fold>LinkedList<>(chain);
        <fold text='val' expand='false'>List<String></fold> guavaFilled = Lists.newArrayList("a", "b");
        <fold text='val' expand='false'>List<String></fold> guavaCopied = Lists.newArrayList(chain);
        <fold text='val' expand='false'>Map<String, Long></fold> guavaMapCopied = Maps.newHashMap(shared);
        <fold text='val' expand='false'>Map<String, Long></fold> filled = new TreeMap<>() <fold text='{...}' expand='true'>{
            <fold text='{...}' expand='true'>{
                put("cpu", 4L);
            }</fold>
        }</fold>;
    }</fold>
}
