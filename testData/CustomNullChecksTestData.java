package data;

import <fold text='...' expand='false'>java.util.Objects;

import com.google.common.base.Preconditions;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkState;</fold>

public class CustomNullChecksTestData {

    private final Catalog catalog = new Catalog();

    public String find(String sku, String warehouse) <fold text='{...}' expand='true'>{
        var item = <fold text='' expand='false'>Checks.requireNotNull(</fold>catalog.lookup(sku)<fold text='!!' expand='false'>)</fold>;
        var shelf = <fold text='requireNotNull' expand='false'>Checks.requireNotNull</fold>(catalog.lookup(warehouse)<fold text=') { ' expand='false'>, </fold>"Unknown warehouse"<fold text=' }' expand='false'>)</fold>;
        var copy = <fold text='' expand='false'>Checks.requireNotNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
        return item + shelf + copy;
    }</fold>

    public void bodyShapes(String sku) <fold text='{...}' expand='true'>{
        <fold text='' expand='false'>Checks.requireNotNull(</fold>sku<fold text='!!' expand='false'>)</fold>;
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

    public String expressions(String sku, String fallback) <fold text='{...}' expand='true'>{
        return <fold text='requireNotNull' expand='false'>Checks.requireNotNull</fold>(sku == null ? fallback : sku);
    }</fold>

    public void notFolded(String sku) <fold text='{...}' expand='true'>{
        LoggingChecks.requireNotNull(sku);
        DefaultingChecks.requireNotNull(sku);
        NullableChecks.requireNotNull(sku);
        new InstanceChecks().requireNotNull(sku);
        Checks.requireNotNull(sku, () -> "sku");
    }</fold>

    static class Catalog <fold text='{...}' expand='true'>{
        String lookup(String key)<fold text=' { ' expand='false'> {
            </fold>return key;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static final class Checks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {
            </fold>return requireNotNull(value<fold text=') { ' expand='false'>, </fold>"Value mustn't be null"<fold text=' }' expand='false'>)</fold>;<fold text=' }' expand='false'>
        }</fold>

        static <T> T requireNotNull(T value, String message) <fold text='{...}' expand='true'>{
            checkArgument(value != null, message);
            return <fold text='' expand='false'>Objects.requireNonNull(</fold>value<fold text='!!' expand='false'>)</fold>;
        }</fold>

        static <T> T requireNotNull(T value, java.util.function.Supplier<String> message)<fold text=' { ' expand='false'> {
            </fold>return value;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static final class StateChecks <fold text='{...}' expand='true'>{
        static <T> T checkNotNull(T value) <fold text='{...}' expand='true'>{
            checkState(value != null, "Not ready");
            return value;
        }</fold>
    }</fold>

    static final class ThrowingChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value) <fold text='{...}' expand='true'>{
            if (value == null) <fold text='{...}' expand='true'>{
                throw new NullPointerException();
            }</fold>
            return value;
        }</fold>

        static <T> T requireNotNull(T value, String message) <fold text='{...}' expand='true'>{
            <fold text='check' expand='false'>if </fold>(value <fold text='!=' expand='false'>==</fold> null)<fold text=' { ' expand='false'> throw new IllegalStateException(</fold>message<fold text=' }' expand='false'>);</fold>
            return value;
        }</fold>
    }</fold>

    static final class DirectChecks <fold text='{...}' expand='true'>{
        static <T> T requireNonNull(T value)<fold text=' { ' expand='false'> {
            </fold>return <fold text='' expand='false'>Preconditions.checkNotNull(</fold>value<fold text='!!' expand='false'>)</fold>;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static final class DelegatingChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {
            </fold>return requireNotNull(value<fold text=') { ' expand='false'>, </fold>"Missing value"<fold text=' }' expand='false'>)</fold>;<fold text=' }' expand='false'>
        }</fold>

        static <T> T requireNotNull(T value, String message)<fold text=' { ' expand='false'> {
            </fold>return <fold text='' expand='false'>DirectChecks.requireNonNull(</fold>value<fold text='!!' expand='false'>)</fold>;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static final class LoggingChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value) <fold text='{...}' expand='true'>{
            if (value == null) <fold text='{...}' expand='true'>{
                System.out.println("missing");
            }</fold>
            return value;
        }</fold>
    }</fold>

    static final class DefaultingChecks <fold text='{...}' expand='true'>{
        static String requireNotNull(String value)<fold text=' { ' expand='false'> {
            </fold>return value == null ? "" : value;<fold text=' }' expand='false'>
        }</fold>
    }</fold>

    static final class NullableChecks <fold text='{...}' expand='true'>{
        static <T> T requireNotNull(T value) <fold text='{...}' expand='true'>{
            checkArgument(value == null, "Must be null");
            return value;
        }</fold>
    }</fold>

    static final class InstanceChecks <fold text='{...}' expand='true'>{
        <T> T requireNotNull(T value)<fold text=' { ' expand='false'> {
            </fold>return <fold text='' expand='false'>Objects.requireNonNull(</fold>value<fold text='!!' expand='false'>)</fold>;<fold text=' }' expand='false'>
        }</fold>
    }</fold>
}
