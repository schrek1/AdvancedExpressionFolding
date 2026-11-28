package data;

import static java.lang.Math.max;

@SuppressWarnings("ALL")
public class KotlinMathTestData {
    private final int[] counts = new int[3];

    public void functions(int first, int second, long total, long limit, double price, double rate, float ratio) {
        int larger = Math.max(first, second);
        int smaller = Math.min(first, second);
        long biggestLong = Math.max(total, limit);
        double cheaper = Math.min(price, rate);
        int magnitude = Math.abs(first);
        double distance = Math.abs(price - rate);
        double root = Math.sqrt(price);
        double down = Math.floor(price);
        double up = Math.ceil(price);
        double squared = Math.pow(price, 2);
        double powered = Math.pow(price, rate);
        long rounded = Math.round(price);
        int roundedRatio = Math.round(ratio);
        int fromCalls = Math.max(getCount(), counts[0]);
        double hypotenuse = Math.sqrt(Math.pow(price, 2) + Math.pow(rate, 2));
        int staticImport = max(first, second);
    }

    public void notFolded(int first, long total, double price, float ratio) {
        long mixedTypes = Math.max(first, total);
        double intBase = Math.pow(first, 2);
        double longExponent = Math.pow(price, total);
        double floatBase = Math.pow(ratio, 2);
        double rootOfInt = Math.sqrt(first);
        double complexBase = Math.pow(price + 1, 2);
        long complexRound = Math.round(price * 2);
        double random = Math.random();
    }

    private int getCount() {
        return counts.length;
    }
}
