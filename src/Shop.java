import java.util.ArrayList;

// The manager: owns the menu, the add-ons, the submitted orders and the customer's draft order,
// and is the only class that checks rules.
// Every method that can fail returns "" for OK, or a plain-English error message.
public class Shop {
    public static final int MAX_PRICE = 5000;
    public static final int MIN_ADD_ON_PRICE = 50;
    public static final int MAX_ADD_ON_PRICE = 700;
    public static final int MIN_QTY = 1;
    public static final int MAX_QTY = 20;
    public static final int FIRST_ORDER_NUMBER = 1001;
    public static final int MAX_NAME_LENGTH = 20;
    // What the customer says when staff hand them someone else's order (D33). PickupPanel adds the angry face.
    public static final String WRONG_CUSTOMER = "This isn't mine!";

    private ArrayList<MenuItem> menuItems;
    private ArrayList<AddOn> addOns;
    private ArrayList<Order> orders;
    private Order draft;
    private int nextOrderNumber;

    public Shop() {
        menuItems = new ArrayList<MenuItem>();
        addOns = new ArrayList<AddOn>();
        orders = new ArrayList<Order>();
        draft = new Order();
        nextOrderNumber = FIRST_ORDER_NUMBER;
    }

    public ArrayList<MenuItem> getMenuItems() {
        return menuItems;
    }

    public ArrayList<AddOn> getAddOns() {
        return addOns;
    }

    // Submitted orders, oldest first.
    public ArrayList<Order> getOrders() {
        return orders;
    }

    // ---------- Menu setup (F1) ----------

    // description says what the item is, e.g. "Latte" for Meotte. It can be "" (D27).
    public String addMenuItem(String name, int basePrice, String sizeSet, String section, boolean available,
                              String description) {
        String error = checkName(name);
        if (error.isEmpty()) {
            error = checkPrice(basePrice);
        }
        if (error.isEmpty() && !SizeSet.isSizeSet(sizeSet)) {
            error = "Please pick a size set.";
        }
        if (error.isEmpty() && !isSection(section)) {
            error = "Please pick a menu section.";
        }
        if (error.isEmpty() && description.contains("|")) {
            error = "The plain name can't contain the | character.";
        }
        if (error.isEmpty()) {
            MenuItem item = new MenuItem(name.trim(), basePrice, sizeSet, section, available);
            item.setDescription(description.trim());
            menuItems.add(item);
        }
        return error;
    }

    public String addAddOn(String name, int price, String kind) {
        String error = checkName(name);
        if (error.isEmpty()) {
            error = checkAddOnPrice(price);
        }
        if (error.isEmpty() && !AddOn.isKind(kind)) {
            error = "Please pick what kind of add-on it is.";
        }
        if (error.isEmpty()) {
            addOns.add(new AddOn(name.trim(), price, kind));
        }
        return error;
    }

    public String allowAddOn(String itemName, String addOnName) {
        MenuItem item = findMenuItem(itemName);
        AddOn addOn = findAddOn(addOnName);
        if (item == null) {
            return "There is no menu item called \"" + itemName + "\".";
        }
        if (addOn == null) {
            return "There is no add-on called \"" + addOnName + "\".";
        }
        if (item.allowsAddOn(addOn)) {
            return addOn.getName() + " is already allowed on " + item.getName() + ".";
        }
        item.allowAddOn(addOn);
        return "";
    }

    public String changeItemPrice(String itemName, int newPrice) {
        MenuItem item = findMenuItem(itemName);
        if (item == null) {
            return "There is no menu item called \"" + itemName + "\".";
        }
        String error = checkPrice(newPrice);
        if (error.isEmpty()) {
            item.setBasePrice(newPrice);
        }
        return error;
    }

    public String changeAddOnPrice(String addOnName, int newPrice) {
        AddOn addOn = findAddOn(addOnName);
        if (addOn == null) {
            return "There is no add-on called \"" + addOnName + "\".";
        }
        String error = checkAddOnPrice(newPrice);
        if (error.isEmpty()) {
            addOn.setPrice(newPrice);
        }
        return error;
    }

    public String setAvailable(String itemName, boolean available) {
        MenuItem item = findMenuItem(itemName);
        if (item == null) {
            return "There is no menu item called \"" + itemName + "\".";
        }
        item.setAvailable(available);
        return "";
    }

    public String setLimited(String itemName, boolean limited) {
        MenuItem item = findMenuItem(itemName);
        if (item == null) {
            return "There is no menu item called \"" + itemName + "\".";
        }
        item.setLimited(limited);
        return "";
    }

    // Finds a menu item by name, ignoring capitals. Returns null if there isn't one.
    public MenuItem findMenuItem(String name) {
        for (MenuItem item : menuItems) {
            if (item.getName().equalsIgnoreCase(name.trim())) {
                return item;
            }
        }
        return null;
    }

    // Finds an add-on by name, ignoring capitals. Returns null if there isn't one.
    public AddOn findAddOn(String name) {
        for (AddOn addOn : addOns) {
            if (addOn.getName().equalsIgnoreCase(name.trim())) {
                return addOn;
            }
        }
        return null;
    }

    // ---------- The customer's draft order (F2) ----------

    public Order getDraft() {
        return draft;
    }

    // Adds a line to the draft if it passes every rule. base is "" except for Build your Meow Pop.
    public String addLine(String itemName, String size, String base, ArrayList<String> addOnNames, int quantity) {
        String error = checkLine(itemName, size, base, addOnNames, quantity);
        if (error.isEmpty()) {
            draft.addLine(makeLine(itemName, size, base, addOnNames, quantity));
        }
        return error;
    }

    // Replaces line number index with a new line (any part can change), if it passes every rule.
    public String editLine(int index, String itemName, String size, String base,
                           ArrayList<String> addOnNames, int quantity) {
        if (index < 0 || index >= draft.getLineCount()) {
            return "Please select a line in your order first.";
        }
        String error = checkLine(itemName, size, base, addOnNames, quantity);
        if (error.isEmpty()) {
            draft.setLine(index, makeLine(itemName, size, base, addOnNames, quantity));
        }
        return error;
    }

    public String removeLine(int index) {
        if (index < 0 || index >= draft.getLineCount()) {
            return "Please select a line in your order first.";
        }
        draft.removeLine(index);
        return "";
    }

    // The line rules: item exists and is available, size is in its set, quantity 1-20,
    // a base only on Build your Meow Pop (and it needs one), add-ons allowed and not repeated.
    private String checkLine(String itemName, String size, String base, ArrayList<String> addOnNames, int quantity) {
        MenuItem item = findMenuItem(itemName);
        if (item == null) {
            return "Please pick a menu item.";
        }
        if (!item.isAvailable()) {
            return "Sorry, " + item.getName() + " is not available right now.";
        }
        if (!SizeSet.hasSize(item.getSizeSet(), size)) {
            return "The size \"" + size + "\" isn't offered for " + item.getName() + ".";
        }
        if (quantity < MIN_QTY || quantity > MAX_QTY) {
            return "Quantity must be from " + MIN_QTY + " to " + MAX_QTY + ".";
        }
        if (item.needsBase() && !BobaBase.isBase(base)) {
            return "Please pick a base for your Meow Pop.";
        }
        if (!item.needsBase() && !base.isEmpty()) {
            return item.getName() + " doesn't have a base to pick.";
        }
        return checkAddOns(item, addOnNames);
    }

    // Each add-on must exist, be allowed on this item, and be chosen only once.
    private String checkAddOns(MenuItem item, ArrayList<String> addOnNames) {
        ArrayList<AddOn> chosen = new ArrayList<AddOn>();
        for (String addOnName : addOnNames) {
            AddOn addOn = findAddOn(addOnName);
            if (addOn == null) {
                return "There is no add-on called \"" + addOnName + "\".";
            }
            if (!item.allowsAddOn(addOn)) {
                return addOn.getName() + " isn't allowed on " + item.getName() + ".";
            }
            if (chosen.contains(addOn)) {
                return addOn.getName() + " is chosen more than once.";
            }
            chosen.add(addOn);
        }
        return "";
    }

    // ---------- Submitting the draft (F5) ----------

    // Submits the draft if it has at least one line, every item is still available (D7) and the
    // customer's name is OK (D31). The submitted order gets the next number (never reused, D6) and
    // the customer's name; the customer gets a fresh draft.
    public String submitDraft(String customerName) {
        if (draft.getLineCount() == 0) {
            return "Please add at least one item to your order first.";
        }
        String name = customerName.trim();
        String nameError = checkCustomerName(name);
        if (!nameError.isEmpty()) {
            return nameError;
        }
        for (OrderLine line : draft.getLines()) {
            if (!line.getItem().isAvailable()) {
                return "Sorry, " + line.getItem().getName()
                        + " is not available any more. Please remove it from your order.";
            }
        }
        draft.submit(nextOrderNumber, name);
        nextOrderNumber = nextOrderNumber + 1;
        orders.add(draft);
        draft = new Order();
        return "";
    }

    // A customer name must be filled in, at most MAX_NAME_LENGTH characters, and have no "|"
    // (the save file uses "|" to separate fields).
    private String checkCustomerName(String name) {
        if (name.isEmpty()) {
            return "Please type a name so we can call you when your order is ready.";
        }
        if (name.length() > MAX_NAME_LENGTH) {
            return "Please use a name of at most " + MAX_NAME_LENGTH + " characters.";
        }
        if (name.contains("|")) {
            return "A name can't contain the | character.";
        }
        return "";
    }

    // The most recently submitted order (to show the customer its number), or null if there are none.
    public Order getLatestOrder() {
        if (orders.isEmpty()) {
            return null;
        }
        return orders.get(orders.size() - 1);
    }

    // ---------- Order queue (F6) ----------

    // Moves a submitted order one step forward: SUBMITTED -> PREPARING -> READY (D5).
    public String advanceOrder(int number) {
        Order order = findOrder(number);
        if (order == null) {
            return "There is no order with that number.";
        }
        if (order.getNextStatus().equals("")) {
            return "Order " + number + " is already " + order.getStatus() + ". It can't move forward.";
        }
        order.advanceStatus();
        return "";
    }

    // The submitted order with this number, or null if there isn't one.
    public Order findOrder(int number) {
        for (Order order : orders) {
            if (order.getNumber() == number) {
                return order;
            }
        }
        return null;
    }

    // The submitted orders with this status, oldest first (orders are kept in the order they were submitted).
    public ArrayList<Order> getOrdersWithStatus(String status) {
        ArrayList<Order> matches = new ArrayList<Order>();
        for (Order order : orders) {
            if (order.getStatus().equals(status)) {
                matches.add(order);
            }
        }
        return matches;
    }

    // ---------- Sales summary (F8) ----------

    // How many orders are completed (READY or PICKED_UP). Only reads the list, so asking twice never changes it.
    public int getCompletedCount() {
        int count = 0;
        for (Order order : orders) {
            if (order.isCompleted()) {
                count = count + 1;
            }
        }
        return count;
    }

    // The agreed totals of all completed orders added up, in cents. Each order is in the list once,
    // so each is counted once.
    public int getSalesTotal() {
        int total = 0;
        for (Order order : orders) {
            if (order.isCompleted()) {
                total = total + order.getTotal();
            }
        }
        return total;
    }

    // ---------- Pickup counter (F10, D33) ----------

    // Staff hand the order with orderNumber to the customer holding ticketNumber.
    // It must be READY and the numbers must match; then it becomes PICKED_UP.
    public String pickUp(int orderNumber, int ticketNumber) {
        Order order = findOrder(orderNumber);
        if (order == null) {
            return "There is no order with that number.";
        }
        if (!order.getStatus().equals(Order.READY)) {
            return "Order " + orderNumber + " is " + order.getStatus() + ", not READY, so it can't be picked up.";
        }
        if (orderNumber != ticketNumber) {
            return WRONG_CUSTOMER;
        }
        order.markPickedUp();
        return "";
    }

    // The customers waiting at the counter: one per READY order, sorted A to Z by name (ignoring capitals).
    // Each new order is slid in before the first name that comes after it.
    public ArrayList<Order> getWaitingCustomers() {
        ArrayList<Order> sorted = new ArrayList<Order>();
        for (Order order : getOrdersWithStatus(Order.READY)) {
            int spot = 0;
            while (spot < sorted.size()
                    && sorted.get(spot).getCustomerName().compareToIgnoreCase(order.getCustomerName()) <= 0) {
                spot = spot + 1;
            }
            sorted.add(spot, order);
        }
        return sorted;
    }

    // Builds the line once checkLine has said it is OK.
    private OrderLine makeLine(String itemName, String size, String base, ArrayList<String> addOnNames, int quantity) {
        ArrayList<AddOn> addOnList = new ArrayList<AddOn>();
        for (String addOnName : addOnNames) {
            addOnList.add(findAddOn(addOnName));
        }
        return new OrderLine(findMenuItem(itemName), size, base, addOnList, quantity);
    }

    // ---------- Used only by ShopFile when loading ----------
    // These put saved data back without re-checking rules (it was checked when first added).

    public void addLoadedMenuItem(MenuItem item) {
        menuItems.add(item);
    }

    public void addLoadedAddOn(AddOn addOn) {
        addOns.add(addOn);
    }

    // Also makes sure the next order number is bigger, so a saved number is never given out again (D6).
    public void addLoadedOrder(Order order) {
        orders.add(order);
        if (order.getNumber() >= nextOrderNumber) {
            nextOrderNumber = order.getNumber() + 1;
        }
    }

    public int getNextOrderNumber() {
        return nextOrderNumber;
    }

    public void setLoadedNextOrderNumber(int number) {
        nextOrderNumber = number;
    }

    // ---------- Shared rule helpers ----------

    // Add-on prices must be from $0.50 to $7.00 (D20).
    private String checkAddOnPrice(int price) {
        if (price < MIN_ADD_ON_PRICE || price > MAX_ADD_ON_PRICE) {
            return "Add-on price must be from " + Money.format(MIN_ADD_ON_PRICE)
                    + " to " + Money.format(MAX_ADD_ON_PRICE) + ".";
        }
        return "";
    }

    // Menu item prices must be more than $0 and at most $50.
    private String checkPrice(int price) {
        if (price <= 0 || price > MAX_PRICE) {
            return "Price must be more than $0 and at most " + Money.format(MAX_PRICE) + ".";
        }
        return "";
    }

    // Names must be filled in, can't contain | or , (the save file uses them), and must be unique.
    // Items and add-ons share one set of names, so "Mango" can't be both.
    private String checkName(String name) {
        if (name.trim().isEmpty()) {
            return "Please type a name.";
        }
        if (name.contains("|") || name.contains(",")) {
            return "Names can't contain | or , characters.";
        }
        if (findMenuItem(name) != null || findAddOn(name) != null) {
            return "The name \"" + name.trim() + "\" is already used.";
        }
        return "";
    }

    private boolean isSection(String section) {
        for (String s : MenuItem.SECTIONS) {
            if (s.equals(section)) {
                return true;
            }
        }
        return false;
    }
}
