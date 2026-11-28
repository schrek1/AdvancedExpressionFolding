package data;

import static java.lang.Math.max;

@SuppressWarnings("ALL")
public class KotlinMathTestData {
    private final int[] counts = new int[3];

    public void functions(int first, int second, long total, long limit, double price, double rate, float ratio) {
        int larger = maxOf(first, second);
        int smaller = minOf(first, second);
        long biggestLong = maxOf(total, limit);
        double cheaper = minOf(price, rate);
        int magnitude = abs(first);
        double distance = abs(price - rate);
        double root = sqrt(price);
        double down = floor(price);
        double up = ceil(price);
        double squared = price.pow(2);
        double powered = price.pow(rate);
        long rounded = price.roundToLong();
        int roundedRatio = ratio.roundToInt();
        int fromCalls = maxOf(getCount(), counts[0]);
        double hypotenuse = sqrt(price.pow(2) + rate.pow(2));
        int staticImport = maxOf(first, second);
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
