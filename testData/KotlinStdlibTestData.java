package data;

import java.util.Locale;

@SuppressWarnings("ALL")
public class KotlinStdlibTestData {

    public void parsing(String count, String total, String price, String ratio, String padded) <fold text='{...}' expand='true'>{
        int parsedCount = <fold text='' expand='false'>Integer.parseInt(</fold>count<fold text='.toInt()' expand='false'>)</fold>;
        long parsedTotal = <fold text='' expand='false'>Long.parseLong(</fold>total<fold text='.toLong()' expand='false'>)</fold>;
        double parsedPrice = <fold text='' expand='false'>Double.parseDouble(</fold>price<fold text='.toDouble()' expand='false'>)</fold>;
        float parsedRatio = <fold text='' expand='false'>Float.parseFloat(</fold>ratio<fold text='.toFloat()' expand='false'>)</fold>;
        int parsedPadded = <fold text='' expand='false'>Integer.parseInt(</fold>padded.trim()<fold text='.toInt()' expand='false'>)</fold>;
    }</fold>

    public void parsingKeptAsJava(String count, String prefix, String hex) <fold text='{...}' expand='true'>{
        int withRadix = Integer.parseInt(hex, 16);
        int fromExpression = Integer.parseInt(prefix + count);
    }</fold>

    public void caseConversion(String name, String code) <fold text='{...}' expand='true'>{
        String lower = name.<fold text='lowercase' expand='false'>toLowerCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
        String upper = code.<fold text='uppercase' expand='false'>toUpperCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
        String trimmedLower = name.trim().<fold text='lowercase' expand='false'>toLowerCase</fold>(<fold text='' expand='false'>Locale.ROOT</fold>);
    }</fold>

    public void caseConversionKeptAsJava(String name, Locale userLocale) <fold text='{...}' expand='true'>{
        String platformDefault = name.toLowerCase();
        String english = name.toLowerCase(Locale.ENGLISH);
        String forUser = name.toUpperCase(userLocale);
    }</fold>
}
