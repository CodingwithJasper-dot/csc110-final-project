// Knows the five fixed size sets (Cat, Boba, Bakery, Bowl, None): their size names, in order,
// how much each size adds to the base price in cents, and the plain name staff see ("Drink", ...).
public class SizeSet {
    public static final String CAT = "Cat";
    public static final String BOBA = "Boba";
    public static final String BAKERY = "Bakery";
    public static final String BOWL = "Bowl";
    public static final String NONE = "None";
    public static final String[] ALL_SETS = {CAT, BOBA, BAKERY, BOWL, NONE};
    // What staff pick in "What is it?". Same order as ALL_SETS, so ITEM_TYPES[i] uses ALL_SETS[i].
    public static final String[] ITEM_TYPES = {"Drink", "Boba drink", "Bakery", "Fruit bowl", "One size"};

    // Returns the size names for a set, smallest first. Unknown set: an empty array.
    public static String[] getSizes(String set) {
        if (set.equals(CAT)) {
            return new String[] {"Meow", "Meowtastic", "Meowgantic"};
        } else if (set.equals(BOBA)) {
            return new String[] {"Meow Pop", "Meow BOOM!"};
        } else if (set.equals(BAKERY)) {
            return new String[] {"Mew", "Meooww", "MRRRR"};
        } else if (set.equals(BOWL)) {
            return new String[] {"Mew", "Meooww", "MRRRR", "Mew Family"};
        } else if (set.equals(NONE)) {
            return new String[] {"One Size"};
        }
        return new String[0];
    }

    // Returns the upcharges in cents, in the same order as getSizes.
    private static int[] getUpcharges(String set) {
        if (set.equals(CAT)) {
            return new int[] {0, 50, 100};
        } else if (set.equals(BOBA)) {
            return new int[] {0, 100};
        } else if (set.equals(BAKERY)) {
            return new int[] {0, 100, 200};
        } else if (set.equals(BOWL)) {
            return new int[] {0, 100, 200, 400};
        } else if (set.equals(NONE)) {
            return new int[] {0};
        }
        return new int[0];
    }

    // Upcharge in cents for a size, or -1 if that size isn't in the set.
    public static int getUpcharge(String set, String size) {
        String[] sizes = getSizes(set);
        int[] upcharges = getUpcharges(set);
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i].equals(size)) {
                return upcharges[i];
            }
        }
        return -1;
    }

    public static boolean hasSize(String set, String size) {
        return getUpcharge(set, size) != -1;
    }

    public static boolean isSizeSet(String name) {
        for (String set : ALL_SETS) {
            if (set.equals(name)) {
                return true;
            }
        }
        return false;
    }

    // "Mew (+$0.00), Meooww (+$1.00), MRRRR (+$2.00)" so staff can see what a set gives.
    public static String getSizesText(String set) {
        String[] sizes = getSizes(set);
        int[] upcharges = getUpcharges(set);
        String text = "";
        for (int i = 0; i < sizes.length; i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + sizes[i] + " (+" + Money.format(upcharges[i]) + ")";
        }
        return text;
    }
}
