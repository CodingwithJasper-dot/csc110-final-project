// One paid extra (oat milk, a popping boba flavor, a cocoa topping) with one flat price
// and a kind, so staff and customers can tell coffee extras, popping boba and toppings apart.
// Prices are int cents, so 75 means $0.75.
public class AddOn {
    public static final String COFFEE_EXTRA = "Coffee extra";
    public static final String POPPING_BOBA = "Popping boba";
    public static final String TOPPING = "Topping";
    public static final String[] KINDS = {COFFEE_EXTRA, POPPING_BOBA, TOPPING};

    private String name;
    private int price;
    private String kind;

    public AddOn(String name, int price, String kind) {
        this.name = name;
        this.price = price;
        this.kind = kind;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getKind() {
        return kind;
    }

    // Only Shop calls this, after it checks the price is in range.
    public void setPrice(int price) {
        this.price = price;
    }

    // True if the text is one of the three kinds.
    public static boolean isKind(String text) {
        for (String kind : KINDS) {
            if (kind.equals(text)) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return name + " (+" + Money.format(price) + ")";
    }
}
