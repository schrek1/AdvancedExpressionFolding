package data;

public class AssertTestData {
    public static void main(String[] args) <fold text='{...}' expand='true'>{
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>args.length <fold text='!=' expand='false'>==</fold> 0<fold text='' expand='false'>) </fold><fold text='' expand='false'><fold text='{...}' expand='true'>{
            throw new IllegalArgumentException()</fold>;<fold text='' expand='false'>
        }</fold></fold>
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>args.length <fold text='!=' expand='false'>==</fold> 1<fold text='' expand='false'>) </fold><fold text=' : ' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='' expand='false'>throw new IllegalArgumentException(</fold>"..."<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>args.length <fold text='!=' expand='false'>==</fold> 2<fold text='' expand='false'>)
         </fold> <fold text=':' expand='false'> </fold> <fold text='' expand='false'>throw new IllegalArgumentException(</fold>"..."<fold text='' expand='false'>)</fold>;
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>args.length <fold text='>=' expand='false'><</fold> 3<fold text='' expand='false'>) </fold><fold text=' : ' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='' expand='false'>throw new IllegalStateException(</fold>"negative quantity"<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
    }</fold>

    static void checkOrder(java.math.BigDecimal amount, java.math.BigDecimal fee) <fold text='{...}' expand='true'>{
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>amount<fold text=' > ' expand='false'>.compareTo(</fold>fee<fold text='' expand='false'>) <fold text='>' expand='false'><=</fold> 0</fold><fold text='' expand='false'>) </fold><fold text=' : ' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='' expand='false'>throw new IllegalArgumentException(</fold>"amount must exceed the fee"<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>amount<fold text=' ≥ ' expand='false'>.compareTo(</fold>fee<fold text='' expand='false'>) <fold text='>=' expand='false'><</fold> 0</fold><fold text='' expand='false'>) </fold><fold text=' : ' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='' expand='false'>throw new IllegalArgumentException(</fold>"amount must cover the fee"<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
        <fold text='assert' expand='false'>if</fold> <fold text='' expand='false'>(</fold>amount<fold text=' ≢ ' expand='false'>.compareTo(</fold>fee<fold text='' expand='false'>) <fold text='!=' expand='false'>==</fold> 0</fold><fold text='' expand='false'>) </fold><fold text=' : ' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='' expand='false'>throw new IllegalArgumentException(</fold>"amount must differ from the fee"<fold text='' expand='false'>)</fold>;<fold text='' expand='false'>
        }</fold></fold>
    }</fold>
}
