import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
