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
        Map<String, Long> ordered = new LinkedHashMap<>();
        Map<String, Long> sorted = new TreeMap<>();
        Map<String, Long> shared = new ConcurrentHashMap<>();
        Map<Unit, Long> perUnit = new EnumMap<>(Unit.class);
        Set<String> orderedIds = new LinkedHashSet<>();
        Set<String> sortedIds = new TreeSet<>();
        List<String> chain = new LinkedList<>();
        List<String> snapshot = new CopyOnWriteArrayList<>();
        Deque<String> pending = new ArrayDeque<>();

        List<String> guavaList = Lists.newArrayList();
        Set<String> guavaSet = Sets.newHashSet();
        Map<String, Long> guavaMap = Maps.newHashMap();
        Map<String, Long> guavaOrdered = Maps.newLinkedHashMap();

        Set<String> ids = Set.of("a", "b");
        Set<String> idsFromArray = Set.of(args);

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
