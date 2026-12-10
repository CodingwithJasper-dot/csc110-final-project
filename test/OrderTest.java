import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

// Tests for the price rules (F3): line price = (base + size upcharge + add-ons) x quantity,
// and the order total adds up every line.
public class OrderTest {

    @Test
    void linePriceIsSizeAndAddOnsTimesQuantity() {
        MenuItem meotte = new MenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true);
        ArrayList<AddOn> addOns = new ArrayList<AddOn>();
        addOns.add(new AddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA));
        OrderLine line = new OrderLine(meotte, "Meowgantic", "", addOns, 2);
        // (4.00 + 1.00 + 0.75) x 2 = 11.50
        assertEquals(1150, line.getLinePrice());
    }

    @Test
    void orderTotalAddsUpEveryLine() {
        MenuItem meotte = new MenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true);
        MenuItem muffin = new MenuItem("Blueberry Muffin", 350, SizeSet.BAKERY, "Bakery", true);
        Order order = new Order();
        order.addLine(new OrderLine(meotte, "Meow", "", new ArrayList<AddOn>(), 2));
        order.addLine(new OrderLine(muffin, "Mew", "", new ArrayList<AddOn>(), 1));
        assertEquals(800 + 350, order.getTotal());
    }

    // ---------- Receipt (F7) ----------

    // A submitted order: order 1001 for Jasper, two Meowgantic Meottes with Oat Milk ($11.50).
    private Order makeSubmittedOrder(MenuItem meotte) {
        ArrayList<AddOn> addOns = new ArrayList<AddOn>();
        addOns.add(new AddOn("Oat Milk", 75, AddOn.COFFEE_EXTRA));
        Order order = new Order();
        order.addLine(new OrderLine(meotte, "Meowgantic", "", addOns, 2));
        order.submit(1001, "Jasper");
        return order;
    }

    @Test
    void receiptShowsNumberNameStatusLinesAndTotal() {
        MenuItem meotte = new MenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true);
        String receipt = makeSubmittedOrder(meotte).getReceiptText();
        assertTrue(receipt.contains("Order 1001"));
        assertTrue(receipt.contains("Jasper"));
        assertTrue(receipt.contains("SUBMITTED"));
        assertTrue(receipt.contains("2 x Meowgantic Meotte"));
        assertTrue(receipt.contains("+ Oat Milk"));
        assertTrue(receipt.contains("Total"));
        assertTrue(receipt.contains("$11.50"));
    }

    @Test
    void receiptKeepsAgreedPriceAfterMenuPriceRises() {
        MenuItem meotte = new MenuItem("Meotte", 400, SizeSet.CAT, "Coffee", true);
        Order order = makeSubmittedOrder(meotte);
        meotte.setBasePrice(600);
        String receipt = order.getReceiptText();
        assertTrue(receipt.contains("$11.50"));
        assertFalse(receipt.contains("$15.50"));
    }
}
