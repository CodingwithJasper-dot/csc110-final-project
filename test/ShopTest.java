import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// Tests for the menu rules in Shop (F1): unique names, price limits, no add-on allowed twice.
public class ShopTest {

    @Test
    void rejectsDuplicateNameIgnoringCapitals() {
        Shop shop = new Shop();
        assertEquals("", shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true));
        assertNotEquals("", shop.addMenuItem("latte", 450, SizeSet.CAT, "Coffee", true));
        assertEquals(1, shop.getMenuItems().size());
    }

    @Test
    void rejectsItemPriceOfZeroOrOverFiftyDollars() {
        Shop shop = new Shop();
        assertNotEquals("", shop.addMenuItem("Latte", 0, SizeSet.CAT, "Coffee", true));
        assertNotEquals("", shop.addMenuItem("Latte", 5001, SizeSet.CAT, "Coffee", true));
        assertEquals("", shop.addMenuItem("Latte", 5000, SizeSet.CAT, "Coffee", true));
    }

    @Test
    void addOnPriceMustBeFiftyCentsToSevenDollars() {
        Shop shop = new Shop();
        assertNotEquals("", shop.addAddOn("Oat Milk", 49, AddOn.COFFEE_EXTRA));
        assertNotEquals("", shop.addAddOn("Oat Milk", 701, AddOn.COFFEE_EXTRA));
        assertEquals("", shop.addAddOn("Oat Milk", 50, AddOn.COFFEE_EXTRA));
        assertNotEquals("", shop.changeAddOnPrice("Oat Milk", 701));
        assertEquals("", shop.changeAddOnPrice("Oat Milk", 700));
    }

    @Test
    void rejectsAllowingSameAddOnTwice() {
        Shop shop = new Shop();
        shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true);
        shop.addAddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA);
        assertEquals("", shop.allowAddOn("Latte", "Oat Milk"));
        assertNotEquals("", shop.allowAddOn("latte", "oat milk"));
        assertEquals(1, shop.findMenuItem("Latte").getAllowedAddOns().size());
    }
}
