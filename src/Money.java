// Turns cents into text like "$4.00", and text typed by staff (like "4.50" or "$4.50") back into cents.
public class Money {

    // 1150 -> "$11.50"
    public static String format(int cents) {
        int dollars = cents / 100;
        int leftover = cents % 100;
        String centsText = "" + leftover;
        if (leftover < 10) {
            centsText = "0" + leftover;
        }
        return "$" + dollars + "." + centsText;
    }

    // "4.50", "$4.50", "4.5" or "4" -> cents. Returns -1 if the text isn't a valid amount.
    public static int parse(String text) {
        String clean = text.trim();
        if (clean.startsWith("$")) {
            clean = clean.substring(1);
        }
        String dollarPart = clean;
        String centPart = "00";
        int dot = clean.indexOf(".");
        if (dot != -1) {
            dollarPart = clean.substring(0, dot);
            centPart = clean.substring(dot + 1);
            if (centPart.length() == 1) {
                centPart = centPart + "0";
            }
        }
        if (dollarPart.isEmpty() || centPart.length() != 2) {
            return -1;
        }
        // BEYOND CSC110: try/catch handles text that isn't a number instead of crashing the app.
        try {
            int dollars = Integer.parseInt(dollarPart);
            int cents = Integer.parseInt(centPart);
            if (dollars < 0 || cents < 0) {
                return -1;
            }
            return dollars * 100 + cents;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
