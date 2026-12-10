import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Saves the Shop to a text file (one record per line, fields separated by |) and loads it back.
// Right now it handles ADDON and ITEM records (the menu); orders come in F9.
public class ShopFile {

    // Writes every add-on, then every menu item. Returns "" if it worked, or an error message.
    public static String save(Shop shop, String path) {
        // BEYOND CSC110: PrintWriter writes text to a file; try/catch handles a file we can't open.
        try {
            PrintWriter out = new PrintWriter(new File(path));
            for (AddOn addOn : shop.getAddOns()) {
                out.println("ADDON|" + addOn.getName() + "|" + addOn.getPrice() + "|" + addOn.getKind());
            }
            for (MenuItem item : shop.getMenuItems()) {
                out.println("ITEM|" + item.getName() + "|" + item.getBasePrice() + "|" + item.getSizeSet()
                        + "|" + item.getSection() + "|" + item.isAvailable() + "|" + item.isLimited() + "|" + item.needsBase() + "|" + item.getDescription()
                        + "|" + joinNames(item.getAllowedAddOns()));
            }
            out.close();
            return "";
        } catch (FileNotFoundException e) {
            return "Could not save to " + path + ".";
        }
    }

    // Fills an empty Shop from the file. Skips broken lines and lists them in the returned warning.
    // Returns "" if every line loaded. A missing file gives a warning and leaves the Shop empty.
    public static String load(Shop shop, String path) {
        String skipped = "";
        // BEYOND CSC110: Scanner can read a file instead of the keyboard; try/catch handles a missing file.
        try {
            Scanner in = new Scanner(new File(path));
            int lineNumber = 0;
            while (in.hasNextLine()) {
                lineNumber++;
                String line = in.nextLine();
                if (!line.trim().isEmpty() && !loadLine(shop, line)) {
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

    // Loads one record. Returns false if the line is broken.
    private static boolean loadLine(Shop shop, String line) {
        // -1 keeps an empty last field (an item with no add-ons) instead of dropping it.
        String[] fields = line.split("\\|", -1);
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
        if (price <= 0 || !SizeSet.isSizeSet(fields[3])) {
            return false;
        }
        boolean available = fields[5].equals("true");
        MenuItem item = new MenuItem(fields[1], price, fields[3], fields[4], available);
        item.setLimited(fields[6].equals("true"));
        item.setNeedsBase(fields[7].equals("true"));
        item.setDescription(fields[8]);
        if (!fields[9].isEmpty()) {
            String[] addOnNames = fields[9].split(",");
            for (String addOnName : addOnNames) {
                AddOn addOn = shop.findAddOn(addOnName);
                if (addOn == null) {
                    return false;
                }
                item.allowAddOn(addOn);
            }
        }
        shop.addLoadedMenuItem(item);
        return true;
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
