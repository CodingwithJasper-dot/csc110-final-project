import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

// Tests for the rules in Shop: menu setup (F1), order lines (F2, F4), submitting an order (F5)
// the order queue (F6), the sales summary (F8) and the pickup counter (F10).
public class ShopTest {

    @Test
    void rejectsDuplicateNameIgnoringCapitals() {
        Shop shop = new Shop();
        assertEquals("", shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true, ""));
        assertNotEquals("", shop.addMenuItem("latte", 450, SizeSet.CAT, "Coffee", true, ""));
        assertEquals(1, shop.getMenuItems().size());
    }

    @Test
    void rejectsItemPriceOfZeroOrOverFiftyDollars() {
        Shop shop = new Shop();
        assertNotEquals("", shop.addMenuItem("Latte", 0, SizeSet.CAT, "Coffee", true, ""));
        assertNotEquals("", shop.addMenuItem("Latte", 5001, SizeSet.CAT, "Coffee", true, ""));
        assertEquals("", shop.addMenuItem("Latte", 5000, SizeSet.CAT, "Coffee", true, ""));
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
        shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true, "");
        shop.addAddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA);
        assertEquals("", shop.allowAddOn("Latte", "Oat Milk"));
        assertNotEquals("", shop.allowAddOn("latte", "oat milk"));
        assertEquals(1, shop.findMenuItem("Latte").getAllowedAddOns().size());
    }

    @Test
    void descriptionShowsInBracketsAndCantContainBar() {
        Shop shop = new Shop();
        assertNotEquals("", shop.addMenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true, "La|tte"));
        assertEquals("", shop.addMenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true, "Latte"));
        assertEquals("", shop.addMenuItem("Cookie", 100, SizeSet.BAKERY, "Bakery", true, ""));
        assertEquals("Meotte (Latte)", shop.findMenuItem("Meotte").getDisplayName());
        assertEquals("Cookie", shop.findMenuItem("Cookie").getDisplayName());
    }

    // ---------- Order lines on the draft (F2, F4) ----------

    // A small shop with a Latte that allows Oat Milk, and a Build your Meow Pop that needs a base.
    private Shop makeOrderingShop() {
        Shop shop = new Shop();
        shop.addAddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA);
        shop.addAddOn("Marshmallows", 50, AddOn.TOPPING);
        shop.addMenuItem("Latte", 400, SizeSet.CAT, "Coffee", true, "");
        shop.allowAddOn("Latte", "Oat Milk");
        shop.addMenuItem("Build your Meow Pop", 699, SizeSet.BOBA, "Boba", true, "");
        shop.findMenuItem("Build your Meow Pop").setNeedsBase(true);
        return shop;
    }

    // Lists of add-on names with zero, one or two names in them.
    private ArrayList<String> names() {
        return new ArrayList<String>();
    }

    private ArrayList<String> names(String first) {
        ArrayList<String> list = names();
        list.add(first);
        return list;
    }

    private ArrayList<String> names(String first, String second) {
        ArrayList<String> list = names(first);
        list.add(second);
        return list;
    }

    @Test
    void quantityMustBeOneToTwenty() {
        Shop shop = makeOrderingShop();
        assertNotEquals("", shop.addLine("Latte", "Meow", "", names(), 0));
        assertNotEquals("", shop.addLine("Latte", "Meow", "", names(), 21));
        assertEquals("", shop.addLine("Latte", "Meow", "", names(), 20));
        assertEquals(1, shop.getDraft().getLineCount());
    }

    @Test
    void rejectsAddOnNotAllowedOrChosenTwice() {
        Shop shop = makeOrderingShop();
        assertNotEquals("", shop.addLine("Latte", "Meow", "", names("Marshmallows"), 1));
        assertNotEquals("", shop.addLine("Latte", "Meow", "", names("Oat Milk", "Oat Milk"), 1));
        assertEquals(0, shop.getDraft().getLineCount());
    }

    @Test
    void rejectsSizeNotInItemsSizeSet() {
        Shop shop = makeOrderingShop();
        assertNotEquals("", shop.addLine("Latte", "Meow BOOM!", "", names(), 1));
        assertNotEquals("", shop.addLine("Latte", "Mew Family", "", names(), 1));
        assertEquals(0, shop.getDraft().getLineCount());
    }

    @Test
    void rejectsUnavailableItem() {
        Shop shop = makeOrderingShop();
        shop.setAvailable("Latte", false);
        assertNotEquals("", shop.addLine("Latte", "Meow", "", names(), 1));
        assertEquals(0, shop.getDraft().getLineCount());
    }

    @Test
    void meowPopNeedsABaseAndOtherItemsHaveNone() {
        Shop shop = makeOrderingShop();
        assertNotEquals("", shop.addLine("Build your Meow Pop", "Meow Pop", "", names(), 1));
        assertNotEquals("", shop.addLine("Latte", "Meow", "Green Tea", names(), 1));
        assertEquals("", shop.addLine("Build your Meow Pop", "Meow Pop", "Green Tea", names(), 1));
        assertEquals("Green Tea", shop.getDraft().getLine(0).getBase());
    }

    // ---------- Submitting the draft (F5) ----------

    @Test
    void cantSubmitEmptyOrder() {
        Shop shop = makeOrderingShop();
        assertNotEquals("", shop.submitDraft("Jasper"));
        assertEquals(0, shop.getOrders().size());
    }

    @Test
    void customerNameIsRequiredUpToTwentyCharactersAndNoBar() {
        Shop shop = makeOrderingShop();
        shop.addLine("Latte", "Meow", "", names(), 1);
        assertNotEquals("", shop.submitDraft("   "));
        assertNotEquals("", shop.submitDraft("Ja|sper"));
        assertNotEquals("", shop.submitDraft("ABCDEFGHIJKLMNOPQRSTU"));
        assertEquals(0, shop.getOrders().size());
        assertEquals("", shop.submitDraft("  Jasper "));
        assertEquals("Jasper", shop.getLatestOrder().getCustomerName());
    }

    @Test
    void submitRejectedIfItemNowUnavailable() {
        Shop shop = makeOrderingShop();
        shop.addLine("Latte", "Meow", "", names(), 1);
        shop.setAvailable("Latte", false);
        String error = shop.submitDraft("Jasper");
        assertTrue(error.contains("Latte"));
        assertEquals(0, shop.getOrders().size());
    }

    @Test
    void submitGivesNumbersAndLocksPrices() {
        Shop shop = makeOrderingShop();
        shop.addLine("Latte", "Meow", "", names(), 2);
        assertEquals("", shop.submitDraft("Jasper"));
        Order first = shop.getLatestOrder();
        assertEquals(1001, first.getNumber());
        assertFalse(first.isDraft());
        assertEquals(0, shop.getDraft().getLineCount());

        shop.changeItemPrice("Latte", 500);
        assertEquals(800, first.getTotal());

        shop.addLine("Latte", "Meow", "", names(), 1);
        assertEquals("", shop.submitDraft("Jasper"));
        assertEquals(1002, shop.getLatestOrder().getNumber());
    }

    // ---------- Order queue (F6) ----------

    // Submits a one-Latte order and returns its number.
    private int submitLatteOrder(Shop shop) {
        shop.addLine("Latte", "Meow", "", names(), 1);
        shop.submitDraft("Jasper");
        return shop.getLatestOrder().getNumber();
    }

    @Test
    void advanceGoesOneStepAtATimeAndStopsAtReady() {
        Shop shop = makeOrderingShop();
        int number = submitLatteOrder(shop);
        assertEquals("", shop.advanceOrder(number));
        assertEquals(Order.PREPARING, shop.findOrder(number).getStatus());
        assertEquals("", shop.advanceOrder(number));
        assertEquals(Order.READY, shop.findOrder(number).getStatus());
        assertNotEquals("", shop.advanceOrder(number));
        assertEquals(Order.READY, shop.findOrder(number).getStatus());
    }

    @Test
    void advancingOrFindingMissingOrderFails() {
        Shop shop = makeOrderingShop();
        submitLatteOrder(shop);
        assertEquals(null, shop.findOrder(9999));
        assertEquals("There is no order with that number.", shop.advanceOrder(9999));
    }

    @Test
    void filterReturnsOnlyOrdersWithThatStatusOldestFirst() {
        Shop shop = makeOrderingShop();
        int first = submitLatteOrder(shop);
        int second = submitLatteOrder(shop);
        int third = submitLatteOrder(shop);
        shop.advanceOrder(second);
        ArrayList<Order> submitted = shop.getOrdersWithStatus(Order.SUBMITTED);
        assertEquals(2, submitted.size());
        assertEquals(first, submitted.get(0).getNumber());
        assertEquals(third, submitted.get(1).getNumber());
        assertEquals(1, shop.getOrdersWithStatus(Order.PREPARING).size());
    }

    // ---------- Sales summary (F8) ----------

    @Test
    void salesCountOnlyReadyOrders() {
        Shop shop = makeOrderingShop();
        int first = submitLatteOrder(shop);
        int second = submitLatteOrder(shop);
        int third = submitLatteOrder(shop);
        shop.advanceOrder(first);
        shop.advanceOrder(first);
        shop.advanceOrder(second);
        shop.advanceOrder(second);
        shop.advanceOrder(third);
        assertEquals(2, shop.getCompletedCount());
        int expected = shop.findOrder(first).getTotal() + shop.findOrder(second).getTotal();
        assertEquals(expected, shop.getSalesTotal());
    }

    @Test
    void viewingSalesTwiceDoesNotDoubleCount() {
        Shop shop = makeOrderingShop();
        int number = submitLatteOrder(shop);
        shop.advanceOrder(number);
        shop.advanceOrder(number);
        int firstLook = shop.getSalesTotal();
        assertEquals(firstLook, shop.getSalesTotal());
        assertEquals(1, shop.getCompletedCount());
        assertEquals(1, shop.getCompletedCount());
    }

    @Test
    void pickUpRejectsWrongCustomer() {
        Shop shop = makeOrderingShop();
        int first = makeReadyOrder(shop);
        int second = makeReadyOrder(shop);
        assertNotEquals("", shop.pickUp(first, second));
        assertEquals(Order.READY, shop.findOrder(first).getStatus());
    }

    @Test
    void pickUpMovesReadyOrderToPickedUp() {
        Shop shop = makeOrderingShop();
        int ready = makeReadyOrder(shop);
        int notReady = submitLatteOrder(shop);
        assertNotEquals("", shop.pickUp(notReady, notReady));
        assertEquals("", shop.pickUp(ready, ready));
        assertEquals(Order.PICKED_UP, shop.findOrder(ready).getStatus());
        assertNotEquals("", shop.pickUp(ready, ready));
    }

    @Test
    void salesSummaryCountsPickedUpOrders() {
        Shop shop = makeOrderingShop();
        int pickedUp = makeReadyOrder(shop);
        int ready = makeReadyOrder(shop);
        shop.pickUp(pickedUp, pickedUp);
        assertEquals(2, shop.getCompletedCount());
        int expected = shop.findOrder(pickedUp).getTotal() + shop.findOrder(ready).getTotal();
        assertEquals(expected, shop.getSalesTotal());
    }

    // Submits a latte order and advances it twice, so it is READY. Returns its number.
    private int makeReadyOrder(Shop shop) {
        int number = submitLatteOrder(shop);
        shop.advanceOrder(number);
        shop.advanceOrder(number);
        return number;
    }
}
