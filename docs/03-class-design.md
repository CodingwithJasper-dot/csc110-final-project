# Class Design (Data Design) — Java Nook
<!-- Written with /class-design on Dec 7. Keep this TRUE as the code changes: Claude reads it before every feature.
Decisions behind it: D1–D17 in docs/decisions.md. -->

## Big picture
`Shop` is the manager: it owns every `ArrayList` (menu items, add-ons, submitted orders), the current draft,
and the next order number, and it checks every rule before changing anything. The Swing panels never change
model objects directly: they call a `Shop` method, and if it returns a non-empty `String`, they show that
message in a pop-up (D15). `ShopFile` saves the `Shop` to `data/shop.txt` and loads it back. All money is
`int` cents (D14); `Money` turns cents into `$4.00` and back.

## Class diagram
```mermaid
classDiagram
    class Shop {
        -ArrayList~MenuItem~ menuItems
        -ArrayList~AddOn~ addOns
        -ArrayList~Order~ orders
        -Order draft
        -int nextOrderNumber
        +addMenuItem(...) String
        +addLine(...) String
        +submitDraft(String) String
        +advanceOrder(int) String
        +getSalesTotal() int
    }
    class MenuItem {
        -String name
        -int basePrice
        -String sizeSet
        -String section
        -boolean available
        -boolean limited
        -ArrayList~AddOn~ allowedAddOns
        +allowsAddOn(AddOn) boolean
        +getPriceForSize(String) int
    }
    class AddOn {
        -String name
        -int price
        -String kind
    }
    class Order {
        -int number
        -String status
        -String customerName
        -ArrayList~OrderLine~ lines
        +getTotal() int
        +submit(int, String)
        +getNextStatus() String
        +getReceiptText() String
    }
    class OrderLine {
        -MenuItem item
        -String size
        -ArrayList~AddOn~ addOns
        -int quantity
        -int agreedLinePrice
        -boolean locked
        +getLinePrice() int
        +lockPrice()
    }
    class SizeSet {
        +String CAT, BOBA, BAKERY, BOWL, NONE
        +getSizes(String)$ String[]
        +getSizesText(String)$ String
        +getUpcharge(String, String)$ int
    }
    class Money {
        +format(int)$ String
        +parse(String)$ int
    }
    class ShopFile {
        +save(Shop, String)$ String
        +load(Shop, String)$ String
    }
    Shop "1" o-- "*" MenuItem
    Shop "1" o-- "*" AddOn
    Shop "1" o-- "*" Order
    Order "1" *-- "*" OrderLine
    OrderLine --> "1" MenuItem
    OrderLine --> "*" AddOn
    MenuItem --> "*" AddOn : allowed
    MenuItem ..> SizeSet
    ShopFile ..> Shop
    MainWindow --> Shop
    MainWindow *-- CustomerPanel
    MainWindow *-- StaffPanel
    StaffPanel *-- MenuSetupPanel
    StaffPanel *-- OrderQueuePanel
```

## Classes
Model classes never import Swing. Prices are always `int` cents.

### `AddOn` — model
**Responsibility:** One paid extra (oat milk, a popping boba flavor, a cocoa topping) with one flat price and a kind (D23).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | e.g. "Oat Milk"; unique, ignoring capitals |
| `price` | `int` | cents, e.g. 75 |
| `kind` | `String` | `COFFEE_EXTRA`, `POPPING_BOBA` or `TOPPING` ("Coffee extra", "Popping boba", "Topping"); `KINDS` lists all three |

| Method | Purpose |
|---|---|
| `AddOn(String name, int price, String kind)` constructor | |
| `static boolean isKind(String text)` | true for one of the three kinds |
| `getName()`, `getPrice()`, `getKind()`, `setPrice(int)` | `setPrice` is only called by `Shop` after it checks the range |
| `toString()` | "Oat Milk (+$0.75)" for lists in the UI |

**CSC110 concepts shown:** class with private fields, constructor, getters/setter, `toString`.

### `SizeSet` — model (helper)
**Responsibility:** Knows the five fixed size sets (D10, D21): their size names, in order, and each size's upcharge.

| Fields | Type | Meaning |
|---|---|---|
| `CAT`, `BOBA`, `BAKERY`, `BOWL`, `NONE` | `public static final String` | "Cat", "Boba", "Bakery", "Bowl", "None" |
| `ALL_SETS` | `public static final String[]` | the five names |
| `ITEM_TYPES` | `public static final String[]` | what staff pick in "What is it?" (Drink, Boba drink, Bakery, Fruit bowl, One size), same order as `ALL_SETS` |

| Method | Purpose |
|---|---|
| `static String[] getSizes(String set)` | Cat → {"Meow","Meowtastic","Meowgantic"}; Boba → {"Meow Pop","Meow BOOM!"}; Bakery → {"Mew","Meooww","MRRRR"}; Bowl → {"Mew","Meooww","MRRRR","Mew Family"}; None → {"One Size"} |
| `static int getUpcharge(String set, String size)` | cents (0, 50, 100, ...); returns -1 if the size isn't in the set |
| `static boolean hasSize(String set, String size)` | true if `getUpcharge` isn't -1 |
| `static boolean isSizeSet(String name)` | true for one of the five names |
| `static String getSizesText(String set)` | "Mew (+$0.00), Meooww (+$1.00), ..." shown in the label under the menu boxes for the selected item |

**CSC110 concepts shown:** `String` constants, arrays, `if/else`, loops searching an array, static methods.

### `MenuItem` — model
**Responsibility:** One drink or food we sell, with its base price (smallest size), size set, section,
whether it is available, and which add-ons it allows.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | unique, ignoring capitals. Never renamed, never deleted (D8) |
| `basePrice` | `int` | cents, price of the first size in its set |
| `sizeSet` | `String` | one of the `SizeSet` constants |
| `section` | `String` | one of `SECTIONS` |
| `available` | `boolean` | unavailable items can't be added or submitted |
| `limited` | `boolean` | a special offer; only a label, still orderable (D22). Starts false |
| `description` | `String` | the plain name, e.g. "Latte" for Meotte; "" if the name already says it (D27). `getDescription()` / `setDescription(String)` |
| `needsBase` | `boolean` | true only for Build your Meow Pop (D25); `needsBase()` / `setNeedsBase(boolean)`. Starts false |
| `allowedAddOns` | `ArrayList<AddOn>` | empty for bakery, bowls, energy drinks |
| `SECTIONS` | `public static final String[]` | "Coffee", "Energy & Refreshers", "Bakery", "Fruit Bowls", "Boba", "Holiday" |

| Method | Purpose |
|---|---|
| `MenuItem(String name, int basePrice, String sizeSet, String section, boolean available)` constructor | starts with no allowed add-ons |
| getters; `setBasePrice(int)`, `setAvailable(boolean)`, `setLimited(boolean)` | setters only called by `Shop` after its checks |
| `void allowAddOn(AddOn addOn)` | adds to `allowedAddOns` |
| `boolean allowsAddOn(AddOn addOn)` | is it in the allowed list? |
| `int getPriceForSize(String size)` | `basePrice` + `SizeSet.getUpcharge(sizeSet, size)` |
| `String getDisplayName()` | "Meotte (Latte)", or just "Cookie" with no description (D27) |
| `toString()` | "Meotte (Latte) — $4.00" (adds "(limited)" and "(unavailable)" when needed) |

**CSC110 concepts shown:** `ArrayList` of objects, object references, `boolean` field, calling another class's method.

### `OrderLine` — model
**Responsibility:** One row of an order: which menu item, which size, which add-ons, how many.
Works out its own line price (D4) and keeps the agreed price once locked (D16).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `item` | `MenuItem` | reference to the menu item |
| `size` | `String` | a size from the item's size set |
| `base` | `String` | (F2, D25) "" for most items; for Build your Meow Pop a full base name from `BobaBase.getBaseName`, e.g. "Green Tea" |
| `addOns` | `ArrayList<AddOn>` | the chosen add-ons (no repeats) |
| `quantity` | `int` | 1–20 |
| `agreedLinePrice` | `int` | cents, set by `lockPrice()` |
| `locked` | `boolean` | true after submit |

| Method | Purpose |
|---|---|
| `OrderLine(MenuItem item, String size, String base, ArrayList<AddOn> addOns, int quantity)` constructor | a new, unlocked line (`base` is "" except for Build your Meow Pop) |
| `OrderLine(..., int agreedLinePrice)` constructor | (F9) used only by `ShopFile` to rebuild a locked line |
| getters | |
| `int getUnitPrice()` | `item.getPriceForSize(size)` + each add-on's price |
| `int getLinePrice()` | if locked: `agreedLinePrice`; else `getUnitPrice() * quantity` |
| `void lockPrice()` | copies `getLinePrice()` into `agreedLinePrice` and sets `locked` |
| `void lockPriceAt(int agreedPrice)` | used only by `ShopFile` when loading: puts back the saved agreed price and sets `locked` |
| `String getDescription()` | "2 x Meowgantic Meotte + Oat Milk — $11.50", or "... Build your Meow Pop (Green Tea) ..." for lists and receipts (also `toString`) |
| `String getItemText()` | "2 x Meowgantic Meotte (Latte)": quantity, size and item only (the customer receipt puts the price and add-ons beside and under it) |

**CSC110 concepts shown:** method overloading (two constructors), for-each loop summing prices, `if/else`, references to other objects.

### `BobaBase` — model (helper)
**Responsibility:** Knows the bases a customer can pick for Build your Meow Pop (D25): Fruit Mix,
Lemonade (Strawberry or Regular), Tea (Green or Black). The base never changes the price.

| Fields / methods | Purpose |
|---|---|
| `BASE_TYPES` (`public static final String[]`) | "Fruit Mix", "Lemonade", "Tea" (the first drop-down) |
| `static String[] getFlavors(String type)` | Lemonade → {"Strawberry", "Regular"}; Tea → {"Green", "Black"}; Fruit Mix → {} (second drop-down hidden) |
| `static String getBaseName(String type, String flavor)` | "Green Tea", "Strawberry Lemonade", "Regular Lemonade", "Fruit Mix" (what `OrderLine.base` stores) |
| `static String getTypeOf(String baseName)` | "Green Tea" → "Tea" (so the screen can show a line's base again when you click it) |
| `static boolean isBase(String name)` | true for one of the five full names |

**How the app knows an item needs a base:** `MenuItem` gets a `boolean needsBase` field, saved as a new `ITEM` field.
Only Build your Meow Pop has it set. `Shop.checkLine` rejects a line for a `needsBase` item with no valid base, and a base on any other item.

**CSC110 concepts shown:** `String` arrays, `if/else`, static helper methods, building a `String`.

### `Order` — model
**Responsibility:** A group of order lines with a number, a status, and a total. Knows its status steps (D5) and builds its receipt text. (Built so far, F2–F6: the lines, line methods, `getTotal`, number, status, `isDraft`, `submit`, `getNextStatus`, `advanceStatus` and `toString`. F7 added `getReceiptText`; F9 added the loading constructor; F10 added `PICKED_UP`, `markPickedUp` and `isCompleted`.)

| Fields (all private) | Type | Meaning |
|---|---|---|
| `DRAFT`, `SUBMITTED`, `PREPARING`, `READY`, `PICKED_UP` | `public static final String` | statuses (PICKED_UP only from the pickup counter, D33) |
| `number` | `int` | 0 while a draft; 1001+ after submit (D6) |
| `status` | `String` | one of the constants |
| `lines` | `ArrayList<OrderLine>` | |

| Method | Purpose |
|---|---|
| `Order()` constructor | empty DRAFT, number 0 |
| `Order(int number, String status, String customerName)` constructor | used only by `ShopFile` when loading |
| getters; `getLineCount()`, `getLine(int index)` | |
| `addLine(OrderLine)`, `setLine(int index, OrderLine)`, `removeLine(int index)` | only called by `Shop` after its checks |
| `boolean isDraft()` | status is DRAFT |
| `int getTotal()` | sum of `getLinePrice()` of every line |
| `void submit(int number, String name)` | locks every line, sets the number and customer name, status → SUBMITTED |
| `String getCustomerName()` | "" for a draft (D31) |
| `String getNextStatus()` | SUBMITTED→PREPARING, PREPARING→READY; `""` for READY or DRAFT |
| `void advanceStatus()` | status = `getNextStatus()` (only called by `Shop` after checking it isn't `""`) |
| `void markPickedUp()` | status → PICKED_UP (only called by `Shop.pickUp` after its checks) |
| `boolean isCompleted()` | READY or PICKED_UP (both count in the sales summary) |
| `String toString()` | queue heading: number, customer name, status, total |
| `String getReceiptText()` | shop name, number, customer name, status, each line (item text + agreed price, add-ons under it), total; plain text 40 letters wide so prices line up (the UI shows it with `Theme.receipt` in a pop-up: staff "Show receipt" and the customer after submit) |

**CSC110 concepts shown:** `String` constants for statuses, `ArrayList` of objects, loops, `if/else` chain, building a `String`.

### `Money` — model (helper)
**Responsibility:** Turns cents into text like "$4.00" and text typed by staff back into cents.

| Method | Purpose |
|---|---|
| `static String format(int cents)` | 1150 → "$11.50" |
| `static int parse(String text)` | "4.50" or "$4.50" → 450; returns -1 if it isn't a valid amount. `// BEYOND CSC110:` uses try/catch around number parsing |

**CSC110 concepts shown:** integer division `/` and remainder `%`, `String` methods.

### `Shop` — manager
**Responsibility:** Owns all the lists and the current draft, and is the **only** class that checks rules.
Every method that can fail returns `""` for OK or an error message (D15).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `menuItems` | `ArrayList<MenuItem>` | the whole menu |
| `addOns` | `ArrayList<AddOn>` | every add-on |
| `orders` | `ArrayList<Order>` | submitted orders, oldest first |
| `draft` | `Order` | the order the customer is building |
| `nextOrderNumber` | `int` | starts at 1001, never goes down (D6) |
| `MIN_QTY`, `MAX_QTY`, `MAX_PRICE`, `MIN_ADD_ON_PRICE`, `MAX_ADD_ON_PRICE` | `public static final int` | 1, 20, 5000, 50, 700 cents |
| `MAX_NAME_LENGTH` | `public static final int` | 20 characters (customer name, D31) |

| Method | Purpose |
|---|---|
| `Shop()` constructor | empty lists, new draft, `nextOrderNumber = 1001` |
| **Menu (F1)** | |
| `String addMenuItem(String name, int basePrice, String sizeSet, String section, boolean available, String description)` | checks name, price, size set, section; description may be "" but can't contain `|` |
| `String addAddOn(String name, int price, String kind)` | checks name, price, and kind |
| `String allowAddOn(String itemName, String addOnName)` | both must exist; not already allowed |
| `String changeItemPrice(String itemName, int newPrice)` / `changeAddOnPrice(...)` | checks price range |
| `String setAvailable(String itemName, boolean available)` | |
| `String setLimited(String itemName, boolean limited)` | item must exist (D22) |
| `MenuItem findMenuItem(String name)` / `AddOn findAddOn(String name)` | ignores capitals; `null` if not found |
| getters for the lists | |
| **Draft (F2–F5)** | |
| `String addLine(String itemName, String size, String base, ArrayList<String> addOnNames, int quantity)` | runs `checkLine`, then adds (`base` is "" except for Build your Meow Pop) |
| `String editLine(int index, ...same...)` | runs `checkLine`, then replaces line `index` (the pop-up keeps the item fixed, D28; `Shop` would allow any part) |
| `String removeLine(int index)` | index must exist |
| `private String checkLine(...)` | item exists and available, size in its set, quantity 1–20, base only (and always) on a `needsBase` item; then `checkAddOns`: each add-on exists, is allowed and not repeated |
| `String submitDraft(String customerName)` | at least one line, every item still available, name filled in (trimmed), at most `MAX_NAME_LENGTH`, no bar character (D31); then `draft.submit(nextOrderNumber, name)`, number + 1, add to `orders`, new draft |
| `Order getDraft()`, `Order getLatestOrder()` | latest = last submitted, to show its number |
| **Queue, receipt, sales (F6–F8)** | |
| `String advanceOrder(int number)` | order must exist and `getNextStatus()` isn't `""` |
| `Order findOrder(int number)` | `null` if not found |
| `ArrayList<Order> getOrdersWithStatus(String status)` | filter, oldest first |
| `int getCompletedCount()` / `int getSalesTotal()` | completed (READY or PICKED_UP) orders only, each counted once |
| `String pickUp(int orderNumber, int ticketNumber)` | F10: order must be READY and the ticket must match (else `WRONG_CUSTOMER`, "This isn't mine!"); then → PICKED_UP |
| `ArrayList<Order> getWaitingCustomers()` | READY orders sorted A to Z by customer name (insertion with a `while` loop) |
| **Used only by `ShopFile`** | |
| `addLoadedMenuItem(MenuItem)`, `addLoadedAddOn(AddOn)`, `addLoadedOrder(Order)`, `getNextOrderNumber()`, `setLoadedNextOrderNumber(int)` | put saved data back without re-running submit rules; `addLoadedOrder` also raises `nextOrderNumber` above the order's number so it is never reused |
| `private String checkPrice(int price)` / `private String checkName(String name)` | shared helpers |

**CSC110 concepts shown:** manager class holding several `ArrayList`s, searching a list with a loop, returning `null`, validation with `if/else`, methods calling helper methods.

### `ShopFile` — file store
**Responsibility:** Writes the whole `Shop` to `data/shop.txt` and reads it back (format below).

| Method | Purpose |
|---|---|
| `static String save(Shop shop, String path)` | writes every record; returns `""` or an error message |
| `static String load(Shop shop, String path)` | fills an empty `Shop`. Skips broken lines and lines that name a missing item; returns a warning listing them (`""` if all fine). Missing file → warning, empty shop, no crash |

**CSC110 concepts shown:** loops over lists, `String.split`, `Integer.parseInt`, `if/else` on record type.
`// BEYOND CSC110:` file reading/writing (`Scanner` on a `File`, `PrintWriter`) and try/catch.

### UI classes — Swing
All marked `// BEYOND CSC110:` (they `extend JFrame`/`JPanel` and use listeners). They hold a reference to the one `Shop`.

| Class | Responsibility |
|---|---|
| `Main` | `main` creates the `Shop`, calls `ShopFile.load`, opens `MainWindow` |
| `StartPanel` | F11 (D36, D37): the bubbly main menu. On a dark roast-brown background, seven `Kitten`s run around and bounce off the edges (a Swing `Timer`); a rounded cream card on top holds a big "Welcome to Java Nook" title and tagline, "Who do you want to play as?" with **Play as Customer** and **Play as Staff** buttons (call `MainWindow.showRole`), and **Quit** (calls `MainWindow.saveAndExit`, so it saves first) |
| `MainWindow` (JFrame) | Starts on `StartPanel` (F11, D36), then shows the Customer or Staff screen (a `CardLayout`), each with a "Playing as" bar and a **← Main menu** button. Saves the whole shop when the window is closed; if saving fails it asks "Close without saving?" (D34) |
| `CustomerPanel` | Menu board (`MenuBoardPanel`, a row of compact add-on cards at its bottom) on the left; at the top right a small floating box (350 x 460) styled as a paper receipt (item left, price right, long names wrapped, add-ons indented, dashed line between lines; click one to change or remove it), with the big total and "Go to checkout" under it. After an item is added it asks "Add another item" or "Continue to checkout" (checkout = order box retitled for checking; Submit comes in F5, D28). Reloads the menu each time the tab opens |
| `ItemDialog` (JDialog) | Pop-up for one item: size (hidden for one-size items), base (Meow Pop only), add-on checkboxes, big "How many?" strip with - and +. New line: Add to order; existing line: Update / Remove. Calls `Shop.addLine` / `editLine` / `removeLine` and shows their errors |
| `StaffPanel` | Holds three inner tabs: `MenuSetupPanel`, `OrderQueuePanel` and `PickupPanel` |
| `MenuBoardPanel` | The customer's menu: one card per section, a button per item ("Meotte (Latte) — $4.00"); unavailable items greyed out; clicking calls `CustomerPanel.itemClicked` (opens an `ItemDialog`). Below: three cards listing every add-on and price by kind |
| `Theme` | Warm brown colors and fonts, plus `panel`, `border`, `button` helpers in that style (not a panel; UI-only) |
| `Kitten` | D37: one cartoon kitten (UI only): position, speed, fur color; `move`, `bounceInside`, `isOffScreen`, and `draw` with circles and triangles, flipped to face the way it runs |
| `BubbleButton` (JButton) | D37: puffy pill-shaped button with a shadow, a shine, and a lighter color under the mouse (main menu) |
| `ChaseLayer` | D37: clear layer on the window's glass pane. On the Customer and Staff screens, every 20–45 seconds a ginger kitten chases a grey one across the bottom and off the screen. Never takes clicks |
| `MenuSetupPanel` | Add item (with optional plain name), add add-on, allow add-on on an item, change prices, mark available/unavailable, mark limited. **Save shop** button writes the menu, add-ons and orders to `data/shop.txt` with `ShopFile.save` |
| `OrderQueuePanel` | List orders with their name and lines (filter by status), find by number, Advance, show receipt pop-up, sales summary |
| `PickupPanel` | F10 (D33): READY orders (oldest first) on the left, waiting customers' tickets (name + order number, A to Z) on the right, **Hand over** button. Wrong match: customer says "This isn't mine! 😠" (or `>:(` if the font can't draw it). Right match: "Thank you!" then staff "No problem! Please come again!" |

## Where the rules live
| Rule | Class.method |
|---|---|
| Line price = (base + size upcharge + add-ons) × qty (D4) | `OrderLine.getUnitPrice` / `getLinePrice` |
| Size upcharges per size set (D10) | `SizeSet.getUpcharge` |
| Order total = sum of line prices | `Order.getTotal` |
| Size must be in the item's size set | `Shop.checkLine` (uses `SizeSet.hasSize`) |
| Add-on must be allowed; no add-on twice (D3) | `Shop.checkLine` (uses `MenuItem.allowsAddOn`) |
| Build your Meow Pop needs a base; other items have none (D25, F2) | `Shop.checkLine` (uses `BobaBase.isBase`) |
| Quantity 1–20 | `Shop.checkLine` |
| Can't add an unavailable item | `Shop.checkLine` |
| Item prices > $0 and ≤ $50; add-on prices $0.50–$7.00 (D20) | `Shop.checkPrice` / `Shop.checkAddOnPrice` |
| Names filled in, unique ignoring capitals (items and add-ons share names, D18), no `\|` or `,` | `Shop.checkName` |
| Can't submit an empty order or one with an unavailable item (D7) | `Shop.submitDraft` |
| Customer name required, 1–20 characters, no bar character (D31) | `Shop.submitDraft` → `checkCustomerName` |
| Prices locked at submit (D7, D16) | `Order.submit` → `OrderLine.lockPrice` |
| Order numbers from 1001, never reused (D6) | `Shop.submitDraft` + `nextOrderNumber` saved in file |
| Submitted order can't be edited or re-submitted | `Shop` only edits `draft`; `submitDraft` replaces it with a new draft |
| Status one step forward only (D5) | `Order.getNextStatus`, checked in `Shop.advanceOrder` |
| Sales = completed (READY or PICKED_UP) orders only, each once | `Order.isCompleted`, `Shop.getCompletedCount` / `getSalesTotal` |
| Pickup only for a READY order handed to the matching ticket (D33) | `Shop.pickUp` |
| Items never deleted (D8) | `Shop` has no remove method for menu items |

## Save file format
One file: `data/shop.txt` (D17). One record per line, fields separated by `|`. Order matters: `NEXT` first,
then `ADDON`s, then `ITEM`s (they name add-ons), then each `ORDER` followed by its `LINE`s.
Lists inside a field (add-on names) are separated by `,`. Prices are cents. Split with `split("\\|", -1)` so an
empty last field (no add-ons) isn't dropped.

```
NEXT|1003
ADDON|Oat Milk|75|Coffee extra
ADDON|Mango|75|Popping boba
ITEM|Meotte|400|Cat|Coffee|true|false|false|Latte|Oat Milk,Extra Shot,Vanilla Syrup
ITEM|Cookie|100|Bakery|Bakery|true|false|false||
ORDER|1001|READY|Jasper
LINE|Meotte|Meowgantic||2|1150|Oat Milk
LINE|Cookie|One Size||1|100|
```
| Record | Fields |
|---|---|
| `NEXT` | next order number |
| `ADDON` | name, price, kind |
| `ITEM` | name, base price, size set, section, available, limited, needs base (D25), plain name (D27, may be empty), allowed add-on names |
| `ORDER` | number, status, customer name (D31) |
| `LINE` | item name, size, base (D34; empty except for Build your Meow Pop), quantity, agreed line price, add-on names (belongs to the `ORDER` above it) |
