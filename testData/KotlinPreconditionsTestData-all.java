package data;

import <fold text='...' expand='false'>java.util.Objects;

import static java.util.Objects.requireNonNull;</fold>

public class KotlinPreconditionsTestData {

    private final String name;
    private boolean connected;

    public KotlinPreconditionsTestData<fold text='(@NonNull ' expand='true'>(</fold>String name)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
        </fold></fold>this.name = <fold text='' expand='false'>Objects.requireNonNull(</fold>name<fold text='' expand='false'>, "name")</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
    </fold>}</fold>

    public void ship<fold text='(@NonNull ' expand='true'>(</fold>String order,<fold text=' @NonNull ' expand='true'> </fold>String customer, int quantity) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>        if (order == null) <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException("order");
        }</fold>
</fold><fold text='' expand='false'>        Objects.requireNonNull(customer, "customer");
</fold>        <fold text='' expand='false'>requireNonNull(</fold>name<fold text='!!' expand='false'>)</fold>;
        <fold text='require' expand='false'>if </fold>(quantity <fold text='>' expand='false'><=</fold> 0)<fold text=' { ' expand='false'>
            throw new IllegalArgumentException(</fold>"Quantity must be positive: <fold text='$' expand='false'>" + </fold>quantity<fold text='"' expand='false'>)</fold><fold text=' }' expand='false'>;</fold>
        <fold text='require' expand='false'>if </fold>(<fold text='' expand='false'>!</fold><fold text='' expand='false'>(</fold>quantity < 100<fold text='' expand='false'>)</fold>)<fold text='' expand='false'> <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException();
        }</fold></fold>
    }</fold>

    public void send(String message) <fold text='{...}' expand='true'>{
        <fold text='check' expand='false'>if </fold>(<fold text='' expand='false'>!</fold>connected) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"Not connected"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='check' expand='false'>if </fold>(message <fold text='==' expand='false'>!=</fold> null) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"Already sent <fold text='$' expand='false'>" + </fold>message<fold text='"' expand='false'>)</fold><fold text=' ' expand='false'>;
        </fold>}</fold>
    }</fold>

    public void restock(String sku,<fold text=' @PositiveOrZero ' expand='true'> </fold>int stock, long reserved, Integer limit, char grade, double price, Object item) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>        if (stock < 0) <fold text='{...}' expand='true'>{
            throw new IllegalArgumentException("stock");
        }</fold>
</fold>        <fold text='check' expand='false'>if </fold>(reserved <fold text='<=' expand='false'>></fold> stock) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"over-reserved"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require' expand='false'>if </fold>(grade <fold text='<' expand='false'>>=</fold> 'C') <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"grade"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require' expand='false'>if </fold>(limit <fold text='==' expand='false'>!=</fold> null <fold text='||' expand='false'>&&</fold> limit <fold text='<' expand='false'>>=</fold> 10) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"limit"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require' expand='false'>if </fold>(sku <fold text='!=' expand='false'>==</fold> null <fold text='&& !' expand='false'>|| </fold>sku.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold>) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"sku"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='check(!' expand='false'>if (</fold>sku.<fold text='b' expand='false'>isB</fold>lank<fold text='' expand='false'>()</fold> <fold text='&&' expand='false'>||</fold> <fold text='' expand='false'>!</fold>(stock < 5 || reserved == 0)) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"restock"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='check' expand='false'>if </fold>(<fold text='' expand='false'>!</fold><fold text='' expand='false'>(</fold>!connected<fold text='' expand='false'>)</fold>) <fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalStateException(</fold>"connected"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require(!' expand='false'>if </fold>(price <= 0)<fold text=') ' expand='false'> </fold><fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"price"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require(!' expand='false'>if </fold>(sku == null || price < 1.0)<fold text=') ' expand='false'> </fold><fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"cheap"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require(!' expand='false'>if </fold>(sku == null || stock < 0 && reserved > 0)<fold text=') ' expand='false'> </fold><fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"mixed"<fold text=' ' expand='false'>);
        </fold>}</fold>
        <fold text='require(!' expand='false'>if </fold>(item <fold text='is' expand='false'>instanceof</fold> String)<fold text=') ' expand='false'> </fold><fold text='{...}' expand='true'>{<fold text=' ' expand='false'>
            throw new IllegalArgumentException(</fold>"item"<fold text=' ' expand='false'>);
        </fold>}</fold>
    }</fold>

    public String describe(int state) <fold text='{...}' expand='true'>{
        switch <fold text='' expand='false'>(</fold>state<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            case 0<fold text=' -> ' expand='false'>:
                </fold>return "new";
            case 1<fold text=' -> ' expand='false'>:
                </fold>return "done";
            default<fold text=' -> ' expand='false'>:
                </fold><fold text='error' expand='false'>throw new IllegalStateException</fold>("Unknown state <fold text='$' expand='false'>" + </fold>state<fold text='")' expand='false'>)</fold>;
        }</fold>
    }</fold>

    public void notFolded(String order, Exception cause) <fold text='{...}' expand='true'>{
        if <fold text='' expand='false'>(</fold>order == null<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            <fold text='' expand='false'>System.out.</fold>println("missing order");
            throw <fold text='' expand='false'>new </fold>IllegalArgumentException("order");
        }</fold>
        if <fold text='' expand='false'>(</fold>order.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold><fold text='TODO' expand='false'>throw new UnsupportedOperationException</fold>("order");<fold text='' expand='false'>
        }</fold></fold>
        if <fold text='' expand='false'>(</fold>order.<fold text='b' expand='false'>isB</fold>lank<fold text='' expand='false'>()</fold><fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
            </fold>throw <fold text='' expand='false'>new </fold>IllegalArgumentException("order", cause);<fold text='' expand='false'>
        }</fold></fold>
        if <fold text='' expand='false'>(</fold>connected<fold text='' expand='false'>)</fold> <fold text='{...}' expand='true'>{
            <fold text='error' expand='false'>throw new IllegalStateException</fold>("connected");
        }</fold> else <fold text='{...}' expand='true'>{
            connected = true;
        }</fold>
        Objects.requireNonNull(order<fold text=')' expand='false'>,</fold> <fold text='{' expand='false'>() -></fold> "order"<fold text=' }' expand='false'>)</fold>;
    }</fold>

    public String label(String order, String customer) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>String</fold> checkedOrder = <fold text='' expand='false'>Objects.requireNonNull(</fold>order<fold text='!!' expand='false'>)</fold>;
        <fold text='' expand='false'>Objects.requireNonNull(</fold>customer<fold text='!!' expand='false'>)</fold>;
        <fold text='requireNotNull' expand='false'>Objects.requireNonNull</fold>(order.<fold text='e' expand='false'>isE</fold>mpty<fold text='' expand='false'>()</fold> ? customer : order);
        return <fold text='' expand='false'>Objects.requireNonNull(</fold>checkedOrder.trim()<fold text='!!' expand='false'>)</fold>;
    }</fold>
}
