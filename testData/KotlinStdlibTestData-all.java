package data;

import java.util.Locale;

@SuppressWarnings("ALL")
public class KotlinStdlibTestData {

    public void parsing(String count, String total, String price, String ratio, String padded) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>int</fold> parsedCount = <fold text='' expand='false'>Integer.parseInt(</fold>count<fold text='.toInt()' expand='false'>)</fold>;
        <fold text='val' expand='false'>long</fold> parsedTotal = <fold text='' expand='false'>Long.parseLong(</fold>total<fold text='.toLong()' expand='false'>)</fold>;
        <fold text='val' expand='false'>double</fold> parsedPrice = <fold text='' expand='false'>Double.parseDouble(</fold>price<fold text='.toDouble()' expand='false'>)</fold>;
        <fold text='val' expand='false'>float</fold> parsedRatio = <fold text='' expand='false'>Float.parseFloat(</fold>ratio<fold text='.toFloat()' expand='false'>)</fold>;
        <fold text='val' expand='false'>int</fold> parsedPadded = <fold text='' expand='false'>Integer.parseInt(</fold>padded.trim()<fold text='.toInt()' expand='false'>)</fold>;
    }</fold>

    public void parsingKeptAsJava(String count, String prefix, String hex) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>int</fold> withRadix = Integer.parseInt(hex, 16);
        <fold text='val' expand='false'>int</fold> fromExpression = Integer.parseInt(prefix + count);
    }</fold>

    public void caseConversion(String name, String code) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>String</fold> lower = name.<fold text='lowercase' expand='false'>toLowerCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
        <fold text='val' expand='false'>String</fold> upper = code.<fold text='uppercase' expand='false'>toUpperCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
        <fold text='val' expand='false'>String</fold> trimmedLower = name.trim().<fold text='lowercase' expand='false'>toLowerCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
    }</fold>

    public void caseConversionKeptAsJava(String name, Locale userLocale) <fold text='{...}' expand='true'>{
        <fold text='val' expand='false'>String</fold> platformDefault = name.toLowerCase();
        <fold text='val' expand='false'>String</fold> english = name.toLowerCase(Locale.ENGLISH);
        <fold text='val' expand='false'>String</fold> forUser = name.toUpperCase(userLocale);
    }</fold>
}
