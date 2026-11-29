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
        Map<String, Long> ordered = <fold text='[:]' expand='false'>new LinkedHashMap<>()</fold>;
        Map<String, Long> sorted = <fold text='[:]' expand='false'>new TreeMap<>()</fold>;
        Map<String, Long> shared = <fold text='[:]' expand='false'>new ConcurrentHashMap<>()</fold>;
        Map<Unit, Long> perUnit = <fold text='[:]' expand='false'>new EnumMap<>(Unit.class)</fold>;
        Set<String> orderedIds = <fold text='[]' expand='false'>new LinkedHashSet<>()</fold>;
        Set<String> sortedIds = <fold text='[]' expand='false'>new TreeSet<>()</fold>;
        List<String> chain = <fold text='[]' expand='false'>new LinkedList<>()</fold>;
        List<String> snapshot = <fold text='[]' expand='false'>new CopyOnWriteArrayList<>()</fold>;
        Deque<String> pending = <fold text='[]' expand='false'>new ArrayDeque<>()</fold>;

        List<String> guavaList = <fold text='[]' expand='false'>Lists.newArrayList()</fold>;
        Set<String> guavaSet = <fold text='[]' expand='false'>Sets.newHashSet()</fold>;
        Map<String, Long> guavaMap = <fold text='[:]' expand='false'>Maps.newHashMap()</fold>;
        Map<String, Long> guavaOrdered = <fold text='[:]' expand='false'>Maps.newLinkedHashMap()</fold>;

        Set<String> ids = <fold text='[' expand='false'>Set.of(</fold>"a", "b"<fold text=']' expand='false'>)</fold>;
        Set<String> idsFromArray = <fold text='[*' expand='false'>Set.of(</fold>args<fold text=']' expand='false'>)</fold>;

        // not folded: constructors and factories that carry configuration or content
        Map<String, Long> reversed = new TreeMap<>(Comparator.reverseOrder());
        Map<String, Long> sized = new LinkedHashMap<>(16);
        Map<Unit, Long> perUnitCopy = new EnumMap<>(perUnit);
        List<String> copied = new LinkedList<>(chain);
        List<String> guavaFilled = Lists.newArrayList("a", "b");
        List<String> guavaCopied = Lists.newArrayList(chain);
        Map<String, Long> guavaMapCopied = Maps.newHashMap(shared);
        Map<String, Long> filled = new TreeMap<>() <fold text='{...}' expand='true'>{
            <fold text='{...}' expand='true'>{
                put("cpu", 4L);
            }</fold>
        }</fold>;
    }</fold>
}
