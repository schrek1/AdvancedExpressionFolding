package data;

import static java.lang.Math.max;

@SuppressWarnings("ALL")
public class KotlinMathTestData {
    private final int[] counts = new int[3];

    public void functions(int first, int second, long total, long limit, double price, double rate, float ratio) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>int</fold> larger = <fold text='maxOf' expand='false'>Math.max</fold>(first, second);
        <fold text='val' expand='false'>int</fold> smaller = <fold text='minOf' expand='false'>Math.min</fold>(first, second);
        <fold text='val' expand='false'>long</fold> biggestLong = <fold text='maxOf' expand='false'>Math.max</fold>(total, limit);
        <fold text='val' expand='false'>double</fold> cheaper = <fold text='minOf' expand='false'>Math.min</fold>(price, rate);
        <fold text='val' expand='false'>int</fold> magnitude = <fold text='' expand='false'>Math.</fold>abs(first);
        <fold text='val' expand='false'>double</fold> distance = <fold text='' expand='false'>Math.</fold>abs(price - rate);
        <fold text='val' expand='false'>double</fold> root = <fold text='' expand='false'>Math.</fold>sqrt(price);
        <fold text='val' expand='false'>double</fold> down = <fold text='' expand='false'>Math.</fold>floor(price);
        <fold text='val' expand='false'>double</fold> up = <fold text='' expand='false'>Math.</fold>ceil(price);
        <fold text='val' expand='false'>double</fold> squared = <fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>2);
        <fold text='val' expand='false'>double</fold> powered = <fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>rate);
        <fold text='val' expand='false'>long</fold> rounded = <fold text='' expand='false'>Math.round(</fold>price<fold text='.roundToLong()' expand='false'>)</fold>;
        <fold text='val' expand='false'>int</fold> roundedRatio = <fold text='' expand='false'>Math.round(</fold>ratio<fold text='.roundToInt()' expand='false'>)</fold>;
        <fold text='val' expand='false'>int</fold> fromCalls = <fold text='maxOf' expand='false'>Math.max</fold>(getCount(), counts[0]);
        <fold text='val' expand='false'>double</fold> hypotenuse = <fold text='' expand='false'>Math.</fold>sqrt(<fold text='' expand='false'>Math.pow(</fold>price<fold text='.pow(' expand='false'>, </fold>2) + <fold text='' expand='false'>Math.pow(</fold>rate<fold text='.pow(' expand='false'>, </fold>2));
        <fold text='val' expand='false'>int</fold> staticImport = <fold text='maxOf' expand='false'>max</fold>(first, second);
    }</fold>

    public void notFolded(int first, long total, double price, float ratio) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>long</fold> mixedTypes = Math.max(first, total);
        <fold text='val' expand='false'>double</fold> intBase = Math.pow(first, 2);
        <fold text='val' expand='false'>double</fold> longExponent = Math.pow(price, total);
        <fold text='val' expand='false'>double</fold> floatBase = Math.pow(ratio, 2);
        <fold text='val' expand='false'>double</fold> rootOfInt = Math.sqrt(first);
        <fold text='val' expand='false'>double</fold> complexBase = Math.pow(price + 1, 2);
        <fold text='val' expand='false'>long</fold> complexRound = Math.round(price * 2);
        <fold text='val' expand='false'>double</fold> random = Math.random();
    }</fold>

    private int getCount()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
        </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>counts.length<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
    </fold>}</fold>
}
