import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests that the menu and orders survive a save -> load round trip, and that a missing file doesn't crash.
public class ShopFileTest {
    private static final String TEST_PATH = "out/test-shop.txt";

    @Test
    void menuSurvivesSaveAndLoad() {
        Shop shop = new Shop();
        shop.addAddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA);
        shop.addAddOn("Mango", 75, AddOn.POPPING_BOBA);
        shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true, "Milky coffee");
        shop.addMenuItem("Cookie", 100, SizeSet.NONE, "Bakery", false, "");
        shop.allowAddOn("Latte", "Oat Milk");
        assertEquals("", shop.setLimited("Latte", true));
        shop.findMenuItem("Latte").setNeedsBase(true);
        assertEquals("", ShopFile.save(shop, TEST_PATH));

        Shop loaded = new Shop();
        assertEquals("", ShopFile.load(loaded, TEST_PATH));
        MenuItem latte = loaded.findMenuItem("Latte");
        assertEquals(400, latte.getBasePrice());
        assertEquals(SizeSet.CAT, latte.getSizeSet());
        assertTrue(latte.allowsAddOn(loaded.findAddOn("Oat Milk")));
        assertFalse(loaded.findMenuItem("Cookie").isAvailable());
        assertTrue(latte.isLimited());
        assertTrue(latte.needsBase());
        assertEquals("Milky coffee", latte.getDescription());
        assertFalse(loaded.findMenuItem("Cookie").needsBase());
        assertEquals(AddOn.POPPING_BOBA, loaded.findAddOn("Mango").getKind());
        assertEquals(AddOn.COFFEE_EXTRA, loaded.findAddOn("Oat Milk").getKind());
        assertFalse(loaded.findMenuItem("Cookie").isLimited());
        assertEquals(2, loaded.getMenuItems().size());
    }

    @Test
    void sampleMenuFileLoadsWithNoSkippedLines() {
        Shop shop = new Shop();
        assertEquals("", ShopFile.load(shop, "data/shop.txt"));
        assertEquals(25, shop.getMenuItems().size());
        assertEquals(15, shop.getAddOns().size());
        assertEquals(3, shop.getOrders().size());
    }

    @Test
    void ordersKeepAgreedPricesStatusAndNameAfterSaveAndLoad() {
        Shop shop = new Shop();
        shop.addAddOn("Mango", 75, AddOn.POPPING_BOBA);
        shop.addMenuItem("Meow Pop", 699, SizeSet.BOBA, "Boba", true, "");
        shop.findMenuItem("Meow Pop").setNeedsBase(true);
        shop.allowAddOn("Meow Pop", "Mango");
        ArrayList<String> mango = new ArrayList<String>();
        mango.add("Mango");
        assertEquals("", shop.addLine("Meow Pop", "Meow BOOM!", "Green Tea", mango, 2));
        assertEquals("", shop.submitDraft("Jasper"));
        int agreedTotal = shop.findOrder(1001).getTotal();
        shop.advanceOrder(1001);
        shop.changeItemPrice("Meow Pop", 999);
        assertEquals("", ShopFile.save(shop, TEST_PATH));

        Shop loaded = new Shop();
        assertEquals("", ShopFile.load(loaded, TEST_PATH));
        Order order = loaded.findOrder(1001);
        assertEquals(Order.PREPARING, order.getStatus());
        assertEquals("Jasper", order.getCustomerName());
        assertEquals(agreedTotal, order.getTotal());
        OrderLine line = order.getLine(0);
        assertEquals("Meow BOOM!", line.getSize());
        assertEquals("Green Tea", line.getBase());
        assertEquals(2, line.getQuantity());
        assertEquals("Mango", line.getAddOns().get(0).getName());
    }

    @Test
    void nextOrderNumberSurvivesSaveAndLoad() {
        Shop shop = new Shop();
        shop.addMenuItem("Cookie", 100, SizeSet.NONE, "Bakery", true, "");
        shop.addLine("Cookie", "One Size", "", new ArrayList<String>(), 1);
        shop.submitDraft("Ana");
        assertEquals("", ShopFile.save(shop, TEST_PATH));

        Shop loaded = new Shop();
        ShopFile.load(loaded, TEST_PATH);
        loaded.addLine("Cookie", "One Size", "", new ArrayList<String>(), 1);
        assertEquals("", loaded.submitDraft("Ben"));
        assertEquals(1002, loaded.getLatestOrder().getNumber());
    }

    @Test
    void missingFileGivesWarningNotCrash() {
        Shop shop = new Shop();
        String warning = ShopFile.load(shop, "out/no-such-file.txt");
        assertFalse(warning.isEmpty());
        assertEquals(0, shop.getMenuItems().size());
    }
}
