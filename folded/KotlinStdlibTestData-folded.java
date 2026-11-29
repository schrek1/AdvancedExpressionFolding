package data;

import java.util.Locale;

@SuppressWarnings("ALL")
public class KotlinStdlibTestData {

    public void parsing(String count, String total, String price, String ratio, String padded) {
        int parsedCount = count.toInt();
        long parsedTotal = total.toLong();
        double parsedPrice = price.toDouble();
        float parsedRatio = ratio.toFloat();
        int parsedPadded = padded.trim().toInt();
    }

    public void parsingKeptAsJava(String count, String prefix, String hex) {
        int withRadix = Integer.parseInt(hex, 16);
        int fromExpression = Integer.parseInt(prefix + count);
    }

    public void caseConversion(String name, String code) {
        String lower = name.lowercase();
        String upper = code.uppercase();
        String trimmedLower = name.trim().lowercase();
    }

    public void caseConversionKeptAsJava(String name, Locale userLocale) {
        String platformDefault = name.toLowerCase();
        String english = name.toLowerCase(Locale.ENGLISH);
        String forUser = name.toUpperCase(userLocale);
    }
}
