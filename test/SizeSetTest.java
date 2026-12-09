import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

// Tests the size upcharges for the bakery and fruit bowl size sets (D21).
public class SizeSetTest {

    @Test
    void bakerySizesAddZeroOneAndTwoDollars() {
        assertEquals(0, SizeSet.getUpcharge(SizeSet.BAKERY, "Mew"));
        assertEquals(100, SizeSet.getUpcharge(SizeSet.BAKERY, "Meooww"));
        assertEquals(200, SizeSet.getUpcharge(SizeSet.BAKERY, "MRRRR"));
        assertEquals(-1, SizeSet.getUpcharge(SizeSet.BAKERY, "Mew Family"));
    }

    @Test
    void mewFamilyBowlAddsFourDollars() {
        assertEquals(400, SizeSet.getUpcharge(SizeSet.BOWL, "Mew Family"));
        MenuItem bowl = new MenuItem("Mixed Fruit Bowl", 300, SizeSet.BOWL, "Fruit Bowls", true);
        assertEquals(700, bowl.getPriceForSize("Mew Family"));
    }
}
