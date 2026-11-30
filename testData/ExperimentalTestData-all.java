package data;

import <fold text='...' expand='false'>java.io.UnsupportedEncodingException;
import java.util.function.Function;</fold>

<fold text='/** {@link com.intellij.advancedExpressionFolding.AdvancedExpressionFoldingSettings.IState#getExperimental()} ...*/' expand='true'>/**
 * {@link com.intellij.advancedExpressionFolding.AdvancedExpressionFoldingSettings.IState#getExperimental()}
 * <p>
 * {@link com.intellij.advancedExpressionFolding.FoldingTest#testExperimentalTestData()}
 */</fold>
@SuppressWarnings("ALL")
public class ExperimentalTestData {

    public class SneakyThrowsExample implements Runnable <fold text='{...}' expand='true'>{

       <fold text=' @SneakyThrows(UnsupportedEncodingException.class) ' expand='true'> </fold>public String utf8ToStringMultiline(byte[] bytes) <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
                </fold><fold text='val' expand='false'>byte[]</fold> bytez = System<fold text='[' expand='false'>.getProperty(</fold>"sort-desc"<fold text=']' expand='false'>)</fold>.<fold text='b' expand='false'>getB</fold>ytes<fold text='' expand='false'>()</fold>;
            <fold text='' expand='true'>    </fold>return <fold text='' expand='false'>new </fold>String(bytez, "UTF-8");<fold text='' expand='true'>
            </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch <fold text='' expand='false'>(</fold>UnsupportedEncodingException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>RuntimeException(e);
            }</fold></fold>
        }</fold>

       <fold text=' @SneakyThrows(NumberFormatException.class) ' expand='true'> </fold>public int parseInteger(String value) <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
                </fold>return <fold text='' expand='false'>Integer.parseInt(</fold>value<fold text='.toInt()' expand='false'>)</fold>;<fold text='' expand='true'>
            </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch <fold text='' expand='false'>(</fold>NumberFormatException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>IllegalArgumentException(e);
            }</fold></fold>
        }</fold>

        public long parseLong(String value) <fold text='{...}' expand='true'>{
            long longValue;
            try <fold text='{...}' expand='true'>{
                <fold text='val' expand='false'>Function<String, Long></fold> longFunction = Long::parseLong;
                longValue = longFunction.apply(value);
            }</fold> catch <fold text='' expand='false'>(</fold>NumberFormatException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>IllegalArgumentException(e);
            }</fold>
            <fold text='' expand='false'>System.out.</fold>println("longValue = <fold text='$' expand='false'>" + </fold>longValue<fold text='")' expand='false'>)</fold>;
            return longValue;
        }</fold>

       <fold text=' @SneakyThrows ' expand='true'> </fold>public void runMultiline() <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
                </fold><fold text='val' expand='false'>var</fold> throwable = <fold text='' expand='false'>new </fold>Throwable();
            <fold text='' expand='true'>    </fold>throw throwable;<fold text='' expand='true'>
            </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch <fold text='' expand='false'>(</fold>Throwable t<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>IllegalStateException(t);
            }</fold></fold>
        }</fold>

       <fold text=' @SneakyThrows(UnsupportedEncodingException.class) ' expand='true'> </fold>public String utf8ToString(byte[] bytes) <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
                </fold>return <fold text='' expand='false'>new </fold>String(System<fold text='[' expand='false'>.getProperty(</fold>"sort-desc"<fold text=']' expand='false'>)</fold>.<fold text='b' expand='false'>getB</fold>ytes<fold text='' expand='false'>()</fold>, "UTF-8");<fold text='' expand='true'>
            </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch <fold text='' expand='false'>(</fold>UnsupportedEncodingException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>RuntimeException(e);
            }</fold></fold>
        }</fold>
       <fold text=' @SneakyThrows ' expand='true'> </fold>public void run() <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
            </fold>throw <fold text='' expand='false'>new </fold>Throwable();<fold text='' expand='true'>
            </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch <fold text='' expand='false'>(</fold>Throwable t<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                throw <fold text='' expand='false'>new </fold>IllegalStateException(t);
            }</fold></fold>
        }</fold>

        class Nagative <fold text='{...}' expand='true'>{
            public String utf8ToString(byte[] bytes) <fold text='{...}' expand='true'>{
                try <fold text='{...}' expand='true'>{
                    return <fold text='' expand='false'>new </fold>String(bytes, "UTF-8");
                }</fold> catch <fold text='' expand='false'>(</fold>UnsupportedEncodingException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                    e.printStackTrace();
                    throw <fold text='' expand='false'>new </fold>RuntimeException(e);
                }</fold>
            }</fold>
            public void run() <fold text='{...}' expand='true'>{
                try <fold text='{...}' expand='true'>{
                    throw <fold text='' expand='false'>new </fold>Throwable();
                }</fold> catch <fold text='' expand='false'>(</fold>Throwable t<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                    throw <fold text='' expand='false'>new </fold>RuntimeException("", t);
                }</fold>
            }</fold>

            public String utf8ToStringMultiline(byte[] bytes) <fold text='{...}' expand='true'>{
                try <fold text='{...}' expand='true'>{
                    <fold text='val' expand='false'>String</fold> charsetName = "UTF-8";
                    return <fold text='' expand='false'>new </fold>String(bytes, charsetName);
                }</fold> catch <fold text='' expand='false'>(</fold>UnsupportedEncodingException e<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                    e.printStackTrace();
                    throw <fold text='' expand='false'>new </fold>RuntimeException(e);
                }</fold>
            }</fold>
            public void runMultiline() <fold text='{...}' expand='true'>{
                try <fold text='{...}' expand='true'>{
                    <fold text='val' expand='false'>Throwable</fold> throwable = <fold text='' expand='false'>new </fold>Throwable();
                    throw throwable;
                }</fold> catch <fold text='' expand='false'>(</fold>Throwable t<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
                    throw <fold text='' expand='false'>new </fold>RuntimeException("", t);
                }</fold>
            }</fold>
        }</fold>
    }</fold>

    static class NamelessAccessorExample <fold text='{...}' expand='true'>{

        private String state;

        void set(String value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>this.state = value<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        String get()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>state<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        void demo() <fold text='{...}' expand='true'>{
            <fold text='val' expand='false'>NamelessAccessorExample</fold> example = <fold text='' expand='false'>new </fold>NamelessAccessorExample();
            example.set("ok");
            <fold text='val' expand='false'>String</fold> current = example<fold text='' expand='false'>.get()</fold>;
            <fold text='' expand='false'>System.out.</fold>println(example<fold text='' expand='false'>.get()</fold>.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold>);
            example.set(example<fold text='' expand='false'>.get()</fold>);
            <fold text='val' expand='false'>String</fold> duplicate = example<fold text='' expand='false'>.get()</fold> + example<fold text='' expand='false'>.get()</fold>;
        }</fold>
    }</fold>

    static class JsonNullableLikeWrapper<T> <fold text='{...}' expand='true'>{

        private T held;

        void set(T newValue)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold>this.held = newValue<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        T get()<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>held<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static class WrapperUsage <fold text='{...}' expand='true'>{

        void demo() <fold text='{...}' expand='true'>{
            <fold text='val' expand='false'>JsonNullableLikeWrapper<String></fold> holder = <fold text='' expand='false'>new </fold>JsonNullableLikeWrapper<>();
            holder.set("ok");
            <fold text='val' expand='false'>String</fold> current = holder<fold text='' expand='false'>.get()</fold>;
            holder.set(holder<fold text='' expand='false'>.get()</fold>);
        }</fold>
    }</fold>

}
