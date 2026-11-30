package data;

import <fold text='...' expand='false'>java.util.Objects;

import com.google.common.base.Preconditions;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;</fold>

public class CustomNullChecksTestData <fold text='{...}' expand='true'>{

    private final Catalog catalog =<fold text=' ::' expand='true'> </fold>new<fold text='' expand='true'> </fold><fold text='' expand='true'>Catalog</fold><fold text='' expand='true'>()</fold>;

    public String find(String sku, String warehouse) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>var</fold> item = Checks.requireNotNull(catalog.lookup(sku));
        <fold text='val' expand='false'>var</fold> shelf = Checks.requireNotNull(catalog.lookup(warehouse), "Unknown warehouse");
        <fold text='val' expand='false'>var</fold> copy = Checks.requireNotNull(sku);
        return item + shelf + copy;
    }</fold>

    public void bodyShapes(String sku) <fold text='{...}' expand='true'>{
        Checks.requireNotNull(sku);
        <fold text='' expand='false'>StateChecks.checkNotNull(</fold>catalog.lookup(sku)<fold text='!!' expand='false'>)</fold>;
        <fold text='' expand='false'>ThrowingChecks.requireNotNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
        <fold text='requireNotNull' expand='false'>ThrowingChecks.requireNotNull</fold>(catalog.lookup(sku)<fold text=') { ' expand='false'>, </fold>"Unknown sku"<fold text=' }' expand='false'>)</fold>;
        <fold text='' expand='false'>DirectChecks.requireNonNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
        <fold text='' expand='false'>DelegatingChecks.requireNotNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
        <fold text='requireNotNull' expand='false'>DelegatingChecks.requireNotNull</fold>(sku<fold text=') { ' expand='false'>, </fold>"Missing sku"<fold text=' }' expand='false'>)</fold>;
    }</fold>

    public void guava(String sku) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>Preconditions.checkNotNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
        <fold text='' expand='false'>Preconditions.checkNotNull(</fold>catalog.lookup(sku)<fold text='!!' expand='false'>)</fold>;
        <fold text='requireNotNull' expand='false'>Preconditions.checkNotNull</fold>(sku<fold text=') { ' expand='false'>, </fold>"sku is required"<fold text=' }' expand='false'>)</fold>;
    }</fold>

    public String expressions(String sku, String fallback) <fold text='{...}' expand='true'>{<fold text=' ' expand='true'>
        </fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>Checks.requireNotNull(sku == null ? fallback : sku)<fold text='' expand='true'>;</fold><fold text=' ' expand='true'>
    </fold>}</fold>

    public void notFolded(String sku) <fold text='{...}' expand='true'>{
        LoggingChecks.requireNotNull(sku);
        DefaultingChecks.requireNotNull(sku);
        NullableChecks.requireNotNull(sku);
        <fold text='' expand='false'>new </fold>InstanceChecks().requireNotNull(sku);
        Checks.requireNotNull(sku<fold text=')' expand='false'>,</fold> <fold text='{' expand='false'>() -></fold> "sku"<fold text=' }' expand='false'>)</fold>;
    }</fold>

    static class Catalog <fold text='{...}' expand='true'>{
        String lookup(String key)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>key<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class Checks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>requireNotNull(value, "Value mustn't be null")<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>

        static <T> T requireNotNull(T value, String message<fold text=' = "Value mustn't be null")' expand='true'>) {
            checkArgument(value != null, message);
            return Objects.requireNonNull(value);
        }</fold>

        static <T> T requireNotNull(T value, java.util.function.Supplier<String> message)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>value<fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class StateChecks <fold text='{...}' expand='true'>{
        static <T> T checkNotNull(T value) <fold text='{...}' expand='true'>{
            checkState(value != null, "Not ready");
            return value;
        }</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class ThrowingChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull<fold text='(@NonNull ' expand='true'>(</fold>T value) <fold text='{...}' expand='true'>{
<fold text='' expand='false'>            if (value == null) <fold text='{...}' expand='true'>{
                throw new NullPointerException();
            }</fold>
</fold>            return value;
        }</fold>

        static <T> T requireNotNull(T value, String message) <fold text='{...}' expand='true'>{
            <fold text='check' expand='false'>if </fold>(value <fold text='!=' expand='false'>==</fold> null)<fold text=' { ' expand='false'> throw new IllegalStateException(</fold>message<fold text=' }' expand='false'>);</fold>
            return value;
        }</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class DirectChecks <fold text='{...}' expand='true'>{
        static <T> T requireNonNull(T value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>Preconditions.checkNotNull(</fold>value<fold text='!!' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class DelegatingChecks <fold text='{...}' expand='true'>{
        <fold text='' expand='true'>static <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold>requireNotNull(value<fold text=') { ' expand='false'>, </fold>"Missing value"<fold text=' }' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold></fold>

        static <T> T requireNotNull(T value, String message<fold text=' = "Missing value")' expand='true'>)</fold><fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>DirectChecks.requireNonNull(</fold>value<fold text='!!' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class LoggingChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value) <fold text='{...}' expand='true'>{
            if <fold text='' expand='false'>(</fold>value == null<fold text='' expand='false'>)</fold> <fold text='' expand='false'><fold text='{...}' expand='true'>{
                </fold><fold text='' expand='false'>System.out.</fold>println("missing");<fold text='' expand='false'>
            }</fold></fold>
            return value;
        }</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class DefaultingChecks <fold text='{...}' expand='true'>{
        static String requireNotNull(String value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>value == null ? "" : </fold>value<fold text=' ?: ""' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class NullableChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value) <fold text='{...}' expand='true'>{
            checkArgument(value == null, "Must be null");
            return value;
        }</fold>
    }</fold>

    static <fold text='' expand='false'>final</fold> class InstanceChecks <fold text='{...}' expand='true'>{
        <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {<fold text=' ' expand='true'>
            </fold></fold><fold text='' expand='true'>return</fold><fold text='' expand='true'> </fold><fold text='' expand='false'>Objects.requireNonNull(</fold>value<fold text='!!' expand='false'>)</fold><fold text='' expand='true'>;</fold><fold text=' ' expand='true'><fold text=' }' expand='false'>
        </fold>}</fold>
    }</fold>
}
