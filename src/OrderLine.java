import java.util.ArrayList;

// One row of an order: which menu item, which size, which base (Meow Pop only), which add-ons,
// and how many. Works out its own price: (base price + size upcharge + add-ons) x quantity (D4).
// At submit the price is locked, so later menu price changes don't change it (D7).
public class OrderLine {
    private MenuItem item;
    private String size;
    private String base;
    private ArrayList<AddOn> addOns;
    private int quantity;
    private int agreedLinePrice;
    private boolean locked;

    // base is "" for every item except Build your Meow Pop.
    public OrderLine(MenuItem item, String size, String base, ArrayList<AddOn> addOns, int quantity) {
        this.item = item;
        this.size = size;
        this.base = base;
        this.addOns = addOns;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        return item;
    }

    public String getSize() {
        return size;
    }

    public String getBase() {
        return base;
    }

    public ArrayList<AddOn> getAddOns() {
        return addOns;
    }

    public int getQuantity() {
        return quantity;
    }

    // The price of one: the item's price in this size, plus every add-on.
    public int getUnitPrice() {
        int price = item.getPriceForSize(size);
        for (AddOn addOn : addOns) {
            price = price + addOn.getPrice();
        }
        return price;
    }

    // Before submit: today's menu prices. After submit: the price agreed at submit.
    public int getLinePrice() {
        if (locked) {
            return agreedLinePrice;
        }
        return getUnitPrice() * quantity;
    }

    // Called once, when the order is submitted: remembers today's price for good.
    public void lockPrice() {
        agreedLinePrice = getLinePrice();
        locked = true;
    }

    // Used only by ShopFile when loading: puts back the price that was agreed at submit.
    public void lockPriceAt(int agreedPrice) {
        agreedLinePrice = agreedPrice;
        locked = true;
    }

    // e.g. "2 x Meowgantic Meotte (Latte) + Oat Milk — $11.50" or "1 x Meow Pop Build your Meow Pop (Green Tea) — $6.99".
    // A chosen base says more than the item's description, so it takes its place in the brackets.
    public String getDescription() {
        String text = getItemText();
        for (AddOn addOn : addOns) {
            text = text + " + " + addOn.getName();
        }
        return text + " — " + Money.format(getLinePrice());
    }

    // Just how many, which size and which item, e.g. "2 x Meowgantic Meotte (Latte)" (no add-ons, no price).
    public String getItemText() {
        String text = quantity + " x ";
        if (!size.equals("One Size")) {
            text = text + size + " ";
        }
        if (base.isEmpty()) {
            return text + item.getDisplayName();
        }
        return text + item.getName() + " (" + base + ")";
    }

    public String toString() {
        return getDescription();
    }
}
