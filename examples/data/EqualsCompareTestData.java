package data;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.util.ObjectUtils;

import static com.google.common.base.Objects.equal;

public class EqualsCompareTestData implements Comparable<EqualsCompareTestData> {
    public static void main(String[] args) {
        EqualsCompareTestData a = new EqualsCompareTestData();
        EqualsCompareTestData b = new EqualsCompareTestData();
        System.out.println(a.equals(b));
        System.out.println(!a.equals(b));
        System.out.println(a.compareTo(b) == 0);
        System.out.println(a.compareTo(b) != 0);

        System.out.println(a.compareTo(b) > 0);
        System.out.println(a.compareTo(b) == 1);
        System.out.println(a.compareTo(b) > -1);
        System.out.println(a.compareTo(b) >= 0); // Should be a >= b

        System.out.println(a.compareTo(b) < 0);
        System.out.println(a.compareTo(b) == -1);
        System.out.println(a.compareTo(b) < 1);
        System.out.println(a.compareTo(b) <= 0); // Should be a <= b
    }

    @Override
    public int compareTo(EqualsCompareTestData o) {
        return 0;
    }

    static void overriddenEquals(Order current, Order patched, Point p, Point q, Money m, Money n, Shape s, Shape t) {
        System.out.println(current.getTags().equals(patched.getTags()));
        System.out.println(!current.getLabels().equals(patched.getLabels()));
        System.out.println(p.equals(q));
        System.out.println(!p.equals(q));
        System.out.println(m.equals(n));
        System.out.println(!m.equals(n));
        System.out.println(s.equals(t)); // equals(Shape) does not override Object.equals: stays unfolded
    }

    static void nullSafeEquals(Order current, Order patched, String name, String other, int[] first, int[] second, boolean force) {
        System.out.println(Objects.equals(current.getTags(), patched.getTags()));
        System.out.println(!Objects.equals(name, other));
        System.out.println(force || Objects.equals(name, other));
        System.out.println(com.google.common.base.Objects.equal(name, other));
        System.out.println(equal(name, other));
        System.out.println(ObjectUtils.nullSafeEquals(name, other));
        System.out.println(Objects.deepEquals(first, second));
        System.out.println(Arrays.equals(first, second));
        System.out.println(Objects.equals(force ? name : other, name));
        System.out.println(Objects.equals(name + other, name));
        System.out.println(force == Objects.equals(name, other));
    }

    record Point(int x, int y) {
    }

    static class Order {
        private List<String> tags;
        private Set<String> labels;

        public List<String> getTags() {
            return tags;
        }

        public Set<String> getLabels() {
            return labels;
        }
    }

    static class Money {
        @Override
        public boolean equals(Object other) {
            return other instanceof Money;
        }
    }

    static class Shape {
        public boolean equals(Shape other) {
            return other != null;
        }
    }
}
