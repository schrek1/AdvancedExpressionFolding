package data;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EmptyCollectionImplementationsTestData {
    enum Unit { SECOND, MINUTE }

    public static void main(String[] args) {
        Map<String, Long> ordered = [:];
        Map<String, Long> sorted = [:];
        Map<String, Long> shared = [:];
        Map<Unit, Long> perUnit = [:];
        Set<String> orderedIds = [];
        Set<String> sortedIds = [];
        List<String> chain = [];
        List<String> snapshot = [];
        Deque<String> pending = [];

        List<String> guavaList = [];
        Set<String> guavaSet = [];
        Map<String, Long> guavaMap = [:];
        Map<String, Long> guavaOrdered = [:];

        Set<String> ids = ["a", "b"];
        Set<String> idsFromArray = [*args];

        // not folded: constructors and factories that carry configuration or content
        Map<String, Long> reversed = new TreeMap<>(Comparator.reverseOrder());
        Map<String, Long> sized = new LinkedHashMap<>(16);
        Map<Unit, Long> perUnitCopy = new EnumMap<>(perUnit);
        List<String> copied = new LinkedList<>(chain);
        List<String> guavaFilled = Lists.newArrayList("a", "b");
        List<String> guavaCopied = Lists.newArrayList(chain);
        Map<String, Long> guavaMapCopied = Maps.newHashMap(shared);
        Map<String, Long> filled = new TreeMap<>() {
            {
                put("cpu", 4L);
            }
        };
    }
}
