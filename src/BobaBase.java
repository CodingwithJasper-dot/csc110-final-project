// Knows the bases a customer can pick for Build your Meow Pop (D25): Fruit Mix,
// Lemonade (Strawberry or Regular), or Tea (Green or Black). The base never changes the price.
public class BobaBase {
    public static final String FRUIT_MIX = "Fruit Mix";
    public static final String LEMONADE = "Lemonade";
    public static final String TEA = "Tea";
    public static final String[] BASE_TYPES = {FRUIT_MIX, LEMONADE, TEA};

    // The flavors for a base type. Fruit Mix has none, so it returns an empty array.
    public static String[] getFlavors(String type) {
        if (type.equals(LEMONADE)) {
            return new String[] {"Strawberry", "Regular"};
        } else if (type.equals(TEA)) {
            return new String[] {"Green", "Black"};
        }
        return new String[0];
    }

    // The full base name stored on an order line, e.g. "Green Tea" or "Fruit Mix".
    public static String getBaseName(String type, String flavor) {
        if (flavor.isEmpty()) {
            return type;
        }
        return flavor + " " + type;
    }

    // The type part of a full base name: "Green Tea" -> "Tea". Returns "" if it isn't a base.
    public static String getTypeOf(String baseName) {
        for (String type : BASE_TYPES) {
            if (baseName.endsWith(type)) {
                return type;
            }
        }
        return "";
    }

    // True for one of the five full base names (Fruit Mix, Strawberry Lemonade, ...).
    public static boolean isBase(String name) {
        for (String type : BASE_TYPES) {
            String[] flavors = getFlavors(type);
            if (flavors.length == 0 && name.equals(type)) {
                return true;
            }
            for (String flavor : flavors) {
                if (name.equals(getBaseName(type, flavor))) {
                    return true;
                }
            }
        }
        return false;
    }
}
