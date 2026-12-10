import java.util.ArrayList;

// One drink or food we sell: its base price (smallest size), size set, menu section, what it is,
// whether it is available, and which add-ons it allows.
public class MenuItem {
    public static final String[] SECTIONS = {
        "Coffee", "Energy & Refreshers", "Bakery", "Fruit Bowls", "Boba", "Holiday"
    };

    private String name;
    private int basePrice;
    private String sizeSet;
    private String section;
    private boolean available;
    private boolean limited;
    private boolean needsBase;
    private String description;
    private ArrayList<AddOn> allowedAddOns;

    public MenuItem(String name, int basePrice, String sizeSet, String section, boolean available) {
        this.name = name;
        this.basePrice = basePrice;
        this.sizeSet = sizeSet;
        this.section = section;
        this.available = available;
        this.limited = false;
        this.needsBase = false;
        this.description = "";
        this.allowedAddOns = new ArrayList<AddOn>();
    }

    public String getName() {
        return name;
    }

    // What the item really is, e.g. "Latte" for Meotte (D27). "" if the name already says it.
    public String getDescription() {
        return description;
    }

    // The name customers see: "Meotte (Latte)", or just "Cookie" when there is no description.
    public String getDisplayName() {
        if (description.isEmpty()) {
            return name;
        }
        return name + " (" + description + ")";
    }

    public int getBasePrice() {
        return basePrice;
    }

    public String getSizeSet() {
        return sizeSet;
    }

    public String getSection() {
        return section;
    }

    public boolean isAvailable() {
        return available;
    }

    // A limited item is a special offer. It is only a label: it can still be ordered.
    public boolean isLimited() {
        return limited;
    }

    // True only for Build your Meow Pop: the customer must pick a base (D25).
    public boolean needsBase() {
        return needsBase;
    }

    public ArrayList<AddOn> getAllowedAddOns() {
        return allowedAddOns;
    }

    // Only Shop calls the setters, after it checks the rules.
    public void setBasePrice(int basePrice) {
        this.basePrice = basePrice;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setLimited(boolean limited) {
        this.limited = limited;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setNeedsBase(boolean needsBase) {
        this.needsBase = needsBase;
    }

    public void allowAddOn(AddOn addOn) {
        allowedAddOns.add(addOn);
    }

    public boolean allowsAddOn(AddOn addOn) {
        return allowedAddOns.contains(addOn);
    }

    // Base price plus the size's upcharge. Only call with a size from this item's set.
    public int getPriceForSize(String size) {
        return basePrice + SizeSet.getUpcharge(sizeSet, size);
    }

    public String toString() {
        String text = getDisplayName() + " — " + Money.format(basePrice);
        if (limited) {
            text = text + " (limited)";
        }
        if (!available) {
            text = text + " (unavailable)";
        }
        return text;
    }
}
