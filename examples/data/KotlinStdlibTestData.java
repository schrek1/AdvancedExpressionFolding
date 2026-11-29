package data;

import java.util.Locale;

@SuppressWarnings("ALL")
public class KotlinStdlibTestData {

    public void parsing(String count, String total, String price, String ratio, String padded) {
        int parsedCount = Integer.parseInt(count);
        long parsedTotal = Long.parseLong(total);
        double parsedPrice = Double.parseDouble(price);
        float parsedRatio = Float.parseFloat(ratio);
        int parsedPadded = Integer.parseInt(padded.trim());
    }

    public void parsingKeptAsJava(String count, String prefix, String hex) {
        int withRadix = Integer.parseInt(hex, 16);
        int fromExpression = Integer.parseInt(prefix + count);
    }

    public void caseConversion(String name, String code) {
        String lower = name.toLowerCase(Locale.ROOT);
        String upper = code.toUpperCase(Locale.ROOT);
        String trimmedLower = name.trim().toLowerCase(Locale.ROOT);
    }

    public void caseConversionKeptAsJava(String name, Locale userLocale) {
        String platformDefault = name.toLowerCase();
        String english = name.toLowerCase(Locale.ENGLISH);
        String forUser = name.toUpperCase(userLocale);
    }
}
