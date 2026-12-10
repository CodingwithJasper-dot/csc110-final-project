import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Saves the whole Shop to a text file (one record per line, fields separated by |) and loads it back:
// the next order number, add-ons, menu items, and every submitted order with its lines.
public class ShopFile {

    // Writes NEXT, then every add-on, menu item, and order (each followed by its lines).
    // Returns "" if it worked, or an error message.
    public static String save(Shop shop, String path) {
        // BEYOND CSC110: PrintWriter writes text to a file; try/catch handles a file we can't open.
        try {
            PrintWriter out = new PrintWriter(new File(path));
            out.println("NEXT|" + shop.getNextOrderNumber());
            for (AddOn addOn : shop.getAddOns()) {
                out.println("ADDON|" + addOn.getName() + "|" + addOn.getPrice() + "|" + addOn.getKind());
            }
            for (MenuItem item : shop.getMenuItems()) {
                out.println("ITEM|" + item.getName() + "|" + item.getBasePrice() + "|" + item.getSizeSet()
                        + "|" + item.getSection() + "|" + item.isAvailable() + "|" + item.isLimited() + "|" + item.needsBase() + "|" + item.getDescription()
                        + "|" + joinNames(item.getAllowedAddOns()));
            }
            for (Order order : shop.getOrders()) {
                saveOrder(out, order);
            }
            out.close();
            return "";
        } catch (FileNotFoundException e) {
            return "Could not save to " + path + ".";
        }
    }

    // One ORDER line, then one LINE per order line (with the price agreed at submit).
    private static void saveOrder(PrintWriter out, Order order) {
        out.println("ORDER|" + order.getNumber() + "|" + order.getStatus() + "|" + order.getCustomerName());
        for (OrderLine line : order.getLines()) {
            out.println("LINE|" + line.getItem().getName() + "|" + line.getSize() + "|" + line.getBase()
                    + "|" + line.getQuantity() + "|" + line.getLinePrice() + "|" + joinNames(line.getAddOns()));
        }
    }

    // Fills an empty Shop from the file. Skips broken lines and lists them in the returned warning.
    // Returns "" if every line loaded. A missing file gives a warning and leaves the Shop empty.
    public static String load(Shop shop, String path) {
        String skipped = "";
        Order currentOrder = null;   // the order that LINE records belong to
        // BEYOND CSC110: Scanner can read a file instead of the keyboard; try/catch handles a missing file.
        try {
            Scanner in = new Scanner(new File(path));
            int lineNumber = 0;
            while (in.hasNextLine()) {
                lineNumber++;
                // -1 keeps an empty last field (no add-ons) instead of dropping it.
                String[] fields = in.nextLine().split("\\|", -1);
                boolean ok = true;
                if (fields[0].equals("ORDER")) {
                    currentOrder = loadOrder(shop, fields);
                    ok = currentOrder != null;
                } else if (fields[0].equals("LINE")) {
                    ok = loadOrderLine(shop, currentOrder, fields);
                } else if (!fields[0].trim().isEmpty()) {
                    ok = loadMenuRecord(shop, fields);
                }
                if (!ok) {
                    skipped = skipped + " " + lineNumber;
                }
            }
            in.close();
        } catch (FileNotFoundException e) {
            return "No save file found at " + path + ". Starting with an empty shop.";
        }
        if (skipped.isEmpty()) {
            return "";
        }
        return "Some lines in " + path + " couldn't be read and were skipped: line" + skipped + ".";
    }

    // Loads a NEXT, ADDON or ITEM record. Returns false if the line is broken.
    private static boolean loadMenuRecord(Shop shop, String[] fields) {
        // fields: NEXT, next order number
        if (fields[0].equals("NEXT") && fields.length == 2) {
            int next = toNumber(fields[1]);
            if (next < Shop.FIRST_ORDER_NUMBER) {
                return false;
            }
            shop.setLoadedNextOrderNumber(next);
            return true;
        }
        // fields: ADDON, name, price, kind
        if (fields[0].equals("ADDON") && fields.length == 4) {
            int price = toNumber(fields[2]);
            if (price <= 0 || !AddOn.isKind(fields[3])) {
                return false;
            }
            shop.addLoadedAddOn(new AddOn(fields[1], price, fields[3]));
            return true;
        }
        if (fields[0].equals("ITEM") && fields.length == 10) {
            return loadItem(shop, fields);
        }
        return false;
    }

    // fields: ITEM, name, base price, size set, section, available, limited, needs base, what it is, allowed add-on names
    private static boolean loadItem(Shop shop, String[] fields) {
        int price = toNumber(fields[2]);
        ArrayList<AddOn> allowed = findAddOns(shop, fields[9]);
        if (price <= 0 || !SizeSet.isSizeSet(fields[3]) || allowed == null) {
            return false;
        }
        boolean available = fields[5].equals("true");
        MenuItem item = new MenuItem(fields[1], price, fields[3], fields[4], available);
        item.setLimited(fields[6].equals("true"));
        item.setNeedsBase(fields[7].equals("true"));
        item.setDescription(fields[8]);
        for (AddOn addOn : allowed) {
            item.allowAddOn(addOn);
        }
        shop.addLoadedMenuItem(item);
        return true;
    }

    // fields: ORDER, number, status, customer name. Returns the new order, or null if the line is broken.
    private static Order loadOrder(Shop shop, String[] fields) {
        if (fields.length != 4) {
            return null;
        }
        int number = toNumber(fields[1]);
        if (number < Shop.FIRST_ORDER_NUMBER || !isSubmittedStatus(fields[2])) {
            return null;
        }
        Order order = new Order(number, fields[2], fields[3]);
        shop.addLoadedOrder(order);
        return order;
    }

    // fields: LINE, item name, size, base, quantity, agreed line price, add-on names.
    // Broken if there is no order above it, or it names an item, size or add-on that doesn't exist.
    private static boolean loadOrderLine(Shop shop, Order order, String[] fields) {
        if (order == null || fields.length != 7) {
            return false;
        }
        MenuItem item = shop.findMenuItem(fields[1]);
        int quantity = toNumber(fields[4]);
        int agreedPrice = toNumber(fields[5]);
        ArrayList<AddOn> addOns = findAddOns(shop, fields[6]);
        if (item == null || !SizeSet.hasSize(item.getSizeSet(), fields[2]) || quantity < Shop.MIN_QTY
                || quantity > Shop.MAX_QTY || agreedPrice < 0 || addOns == null) {
            return false;
        }
        OrderLine line = new OrderLine(item, fields[2], fields[3], addOns, quantity);
        line.lockPriceAt(agreedPrice);
        order.addLine(line);
        return true;
    }

    // Saved orders are always past DRAFT.
    private static boolean isSubmittedStatus(String status) {
        return status.equals(Order.SUBMITTED) || status.equals(Order.PREPARING) || status.equals(Order.READY)
                || status.equals(Order.PICKED_UP);
    }

    // The add-ons named in "Oat Milk,Extra Shot" ("" means none). Returns null if a name isn't an add-on.
    private static ArrayList<AddOn> findAddOns(Shop shop, String names) {
        ArrayList<AddOn> found = new ArrayList<AddOn>();
        if (names.isEmpty()) {
            return found;
        }
        for (String name : names.split(",")) {
            AddOn addOn = shop.findAddOn(name);
            if (addOn == null) {
                return null;
            }
            found.add(addOn);
        }
        return found;
    }

    // "Oat Milk,Extra Shot" from a list of add-ons.
    private static String joinNames(ArrayList<AddOn> addOns) {
        String text = "";
        for (int i = 0; i < addOns.size(); i++) {
            if (i > 0) {
                text = text + ",";
            }
            text = text + addOns.get(i).getName();
        }
        return text;
    }

    // Turns text into a whole number, or -1 if it isn't one.
    private static int toNumber(String text) {
        // BEYOND CSC110: try/catch stops a bad number in the file from crashing the app.
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
