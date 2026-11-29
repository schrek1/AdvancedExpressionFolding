package data;

import static java.lang.Math.max;

@SuppressWarnings("ALL")
public class KotlinMathTestData {
    private final int[] counts = new int[3];

    public void functions(int first, int second, long total, long limit, double price, double rate, float ratio) <fold text='{...}' expand='true'>{
        int larger = <fold text='maxOf' expand='false'>Math.max</fold>(first, second);
        int smaller = <fold text='minOf' expand='false'>Math.min</fold>(first, second);
        long biggestLong = <fold text='maxOf' expand='false'>Math.max</fold>(total, limit);
        double cheaper = <fold text='minOf' expand='false'>Math.min</fold>(price, rate);
        int magnitude = <fold text='' expand='false'>Math.</fold>abs(first);
        double distance = <fold text='' expand='false'>Math.</fold>abs(price - rate);
        double root = <fold text='' expand='false'>Math.</fold>sqrt(price);
        double down = <fold text='' expand='false'>Math.</fold>floor(price);
        double up = <fold text='' expand='false'>Math.</fold>ceil(price);
        double squared = <fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>2);
        double powered = <fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>rate);
        long rounded = <fold text='' expand='false'>Math.round(</fold>price<fold text='.roundToLong()' expand='false'>)</fold>;
        int roundedRatio = <fold text='' expand='false'>Math.round(</fold>ratio<fold text='.roundToInt()' expand='false'>)</fold>;
        int fromCalls = <fold text='maxOf' expand='false'>Math.max</fold>(getCount(), counts[0]);
        double hypotenuse = <fold text='' expand='false'>Math.</fold>sqrt(<fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>2) + <fold text='' expand='false'>Math.pow(</fold>rate<fold text='.pow(' expand='false'>, </fold>2));
        int staticImport = <fold text='maxOf' expand='false'>max</fold>(first, second);
    }</fold>

    public void notFolded(int first, long total, double price, float ratio) <fold text='{...}' expand='true'>{
        long mixedTypes = Math.max(first, total);
        double intBase = Math.pow(first, 2);
        double longExponent = Math.pow(price, total);
        double floatBase = Math.pow(ratio, 2);
        double rootOfInt = Math.sqrt(first);
        double complexBase = Math.pow(price + 1, 2);
        long complexRound = Math.round(price * 2);
        double random = Math.random();
    }</fold>

    private int getCount()<fold text=' { ' expand='false'> {
        </fold>return counts.length;<fold text=' }' expand='false'>
    }</fold>
}
