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
        +submitDraft() String
        +advanceOrder(int) String
        +getSalesTotal() int
    }
    class MenuItem {
        -String name
        -int basePrice
        -String sizeSet
        -String section
        -boolean available
        -ArrayList~AddOn~ allowedAddOns
        +allowsAddOn(AddOn) boolean
        +getPriceForSize(String) int
    }
    class AddOn {
        -String name
        -int price
    }
    class Order {
        -int number
        -String status
        -ArrayList~OrderLine~ lines
        +getTotal() int
        +submit(int)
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
        +String CAT, BOBA, BOWL, NONE
        +getSizes(String)$ String[]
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
**Responsibility:** One paid extra (oat milk, a popping boba flavor, a cocoa topping) with one flat price.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | e.g. "Oat Milk"; unique, ignoring capitals |
| `price` | `int` | cents, e.g. 75 |

| Method | Purpose |
|---|---|
| `AddOn(String name, int price)` constructor | |
| `getName()`, `getPrice()`, `setPrice(int)` | `setPrice` is only called by `Shop` after it checks the range |
| `toString()` | "Oat Milk (+$0.75)" for lists in the UI |

**CSC110 concepts shown:** class with private fields, constructor, getters/setter, `toString`.

### `SizeSet` — model (helper)
**Responsibility:** Knows the four fixed size sets (D10): their size names, in order, and each size's upcharge.

| Fields | Type | Meaning |
|---|---|---|
| `CAT`, `BOBA`, `BOWL`, `NONE` | `public static final String` | "Cat", "Boba", "Bowl", "None" |
| `ALL_SETS` | `public static final String[]` | the four names, for the staff drop-down |

| Method | Purpose |
|---|---|
| `static String[] getSizes(String set)` | Cat → {"Meow","Meowtastic","Meowgantic"}; Boba → {"Meow Pop","Meow BOOM!"}; Bowl → {"Small","Medium","Large","Family"}; None → {"One Size"} |
| `static int getUpcharge(String set, String size)` | cents (0, 50, 100, ...); returns -1 if the size isn't in the set |
| `static boolean hasSize(String set, String size)` | true if `getUpcharge` isn't -1 |
| `static boolean isSizeSet(String name)` | true for one of the four names |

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
| `allowedAddOns` | `ArrayList<AddOn>` | empty for bakery, bowls, energy drinks |
| `SECTIONS` | `public static final String[]` | "Coffee", "Energy & Refreshers", "Bakery", "Fruit Bowls", "Boba", "Holiday" |

| Method | Purpose |
|---|---|
| `MenuItem(String name, int basePrice, String sizeSet, String section, boolean available)` constructor | starts with no allowed add-ons |
| getters; `setBasePrice(int)`, `setAvailable(boolean)` | setters only called by `Shop` after its checks |
| `void allowAddOn(AddOn addOn)` | adds to `allowedAddOns` |
| `boolean allowsAddOn(AddOn addOn)` | is it in the allowed list? |
| `int getPriceForSize(String size)` | `basePrice` + `SizeSet.getUpcharge(sizeSet, size)` |
| `toString()` | "Latte — $4.00" (adds "(unavailable)" when needed) |

**CSC110 concepts shown:** `ArrayList` of objects, object references, `boolean` field, calling another class's method.

### `OrderLine` — model
**Responsibility:** One row of an order: which menu item, which size, which add-ons, how many.
Works out its own line price (D4) and keeps the agreed price once locked (D16).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `item` | `MenuItem` | reference to the menu item |
| `size` | `String` | a size from the item's size set |
| `addOns` | `ArrayList<AddOn>` | the chosen add-ons (no repeats) |
| `quantity` | `int` | 1–20 |
| `agreedLinePrice` | `int` | cents, set by `lockPrice()` |
| `locked` | `boolean` | true after submit |

| Method | Purpose |
|---|---|
| `OrderLine(MenuItem item, String size, ArrayList<AddOn> addOns, int quantity)` constructor | a new, unlocked line |
| `OrderLine(..., int agreedLinePrice)` constructor | used only by `ShopFile` to rebuild a locked line |
| getters | |
| `int getUnitPrice()` | `item.getPriceForSize(size)` + each add-on's price |
| `int getLinePrice()` | if locked: `agreedLinePrice`; else `getUnitPrice() * quantity` |
| `void lockPrice()` | copies `getLinePrice()` into `agreedLinePrice` and sets `locked` |
| `String getDescription()` | "2 x Meowgantic Latte + Oat Milk — $11.50" for lists and receipts |

**CSC110 concepts shown:** method overloading (two constructors), for-each loop summing prices, `if/else`, references to other objects.

### `Order` — model
**Responsibility:** A group of order lines with a number, a status, and a total. Knows its status steps (D5) and builds its receipt text.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `DRAFT`, `SUBMITTED`, `PREPARING`, `READY` | `public static final String` | statuses |
| `number` | `int` | 0 while a draft; 1001+ after submit (D6) |
| `status` | `String` | one of the constants |
| `lines` | `ArrayList<OrderLine>` | |

| Method | Purpose |
|---|---|
| `Order()` constructor | empty DRAFT, number 0 |
| `Order(int number, String status)` constructor | used only by `ShopFile` when loading |
| getters; `getLineCount()`, `getLine(int index)` | |
| `addLine(OrderLine)`, `setLine(int index, OrderLine)`, `removeLine(int index)` | only called by `Shop` after its checks |
| `boolean isDraft()` | status is DRAFT |
| `int getTotal()` | sum of `getLinePrice()` of every line |
| `void submit(int number)` | locks every line, sets the number, status → SUBMITTED |
| `String getNextStatus()` | SUBMITTED→PREPARING, PREPARING→READY; `""` for READY or DRAFT |
| `void advanceStatus()` | status = `getNextStatus()` (only called by `Shop` after checking it isn't `""`) |
| `String getReceiptText()` | number, status, each line's description, total (plain text; the UI puts it in a pop-up) |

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
| `MIN_QTY`, `MAX_QTY`, `MAX_PRICE` | `public static final int` | 1, 20, 5000 cents |

| Method | Purpose |
|---|---|
| `Shop()` constructor | empty lists, new draft, `nextOrderNumber = 1001` |
| **Menu (F1)** | |
| `String addMenuItem(String name, int basePrice, String sizeSet, String section, boolean available)` | checks name, price, size set, section |
| `String addAddOn(String name, int price)` | checks name and price |
| `String allowAddOn(String itemName, String addOnName)` | both must exist; not already allowed |
| `String changeItemPrice(String itemName, int newPrice)` / `changeAddOnPrice(...)` | checks price range |
| `String setAvailable(String itemName, boolean available)` | |
| `MenuItem findMenuItem(String name)` / `AddOn findAddOn(String name)` | ignores capitals; `null` if not found |
| getters for the lists | |
| **Draft (F2–F5)** | |
| `String addLine(String itemName, String size, ArrayList<String> addOnNames, int quantity)` | runs `checkLine`, then adds |
| `String editLine(int index, ...same...)` | runs `checkLine`, then replaces line `index` |
| `String removeLine(int index)` | index must exist |
| `private String checkLine(...)` | item exists and available, size in its set, quantity 1–20, each add-on allowed and not repeated |
| `String submitDraft()` | at least one line, every item still available; then `draft.submit(nextOrderNumber)`, number + 1, add to `orders`, new draft |
| `Order getDraft()`, `Order getLatestOrder()` | latest = last submitted, to show its number |
| **Queue, receipt, sales (F6–F8)** | |
| `String advanceOrder(int number)` | order must exist and `getNextStatus()` isn't `""` |
| `Order findOrder(int number)` | `null` if not found |
| `ArrayList<Order> getOrdersWithStatus(String status)` | filter, oldest first |
| `int getReadyCount()` / `int getSalesTotal()` | READY orders only, each counted once |
| **Used only by `ShopFile`** | |
| `addLoadedMenuItem(MenuItem)`, `addLoadedAddOn(AddOn)`, `addLoadedOrder(Order)`, `getNextOrderNumber()`, `setNextOrderNumber(int)` | put saved data back without re-running submit rules |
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
| `MainWindow` (JFrame) | Two tabs: Customer, Staff (D1). **Save** button; saves on window close |
| `CustomerPanel` | Pick item / size / add-ons / quantity, add-edit-remove lines, live line prices + total, Submit |
| `StaffPanel` | Holds two inner tabs: `MenuSetupPanel` and `OrderQueuePanel` |
| `MenuSetupPanel` | Add item, add add-on, allow add-on on an item, change prices, mark available/unavailable |
| `OrderQueuePanel` | List orders (filter by status), find by number, Advance, show receipt pop-up, sales summary |

## Where the rules live
| Rule | Class.method |
|---|---|
| Line price = (base + size upcharge + add-ons) × qty (D4) | `OrderLine.getUnitPrice` / `getLinePrice` |
| Size upcharges per size set (D10) | `SizeSet.getUpcharge` |
| Order total = sum of line prices | `Order.getTotal` |
| Size must be in the item's size set | `Shop.checkLine` (uses `SizeSet.hasSize`) |
| Add-on must be allowed; no add-on twice (D3) | `Shop.checkLine` (uses `MenuItem.allowsAddOn`) |
| Quantity 1–20 | `Shop.checkLine` |
| Can't add an unavailable item | `Shop.checkLine` |
| Prices > $0 and ≤ $50 | `Shop.checkPrice` (used by add/change methods) |
| Names filled in, unique ignoring capitals, no `\|` or `,` | `Shop.checkName` |
| Can't submit an empty order or one with an unavailable item (D7) | `Shop.submitDraft` |
| Prices locked at submit (D7, D16) | `Order.submit` → `OrderLine.lockPrice` |
| Order numbers from 1001, never reused (D6) | `Shop.submitDraft` + `nextOrderNumber` saved in file |
| Submitted order can't be edited or re-submitted | `Shop` only edits `draft`; `submitDraft` replaces it with a new draft |
| Status one step forward only (D5) | `Order.getNextStatus`, checked in `Shop.advanceOrder` |
| Sales = READY orders only, each once | `Shop.getReadyCount` / `getSalesTotal` |
| Items never deleted (D8) | `Shop` has no remove method for menu items |

## Save file format
One file: `data/shop.txt` (D17). One record per line, fields separated by `|`. Order matters: `NEXT` first,
then `ADDON`s, then `ITEM`s (they name add-ons), then each `ORDER` followed by its `LINE`s.
Lists inside a field (add-on names) are separated by `,`. Prices are cents. Split with `split("\\|", -1)` so an
empty last field (no add-ons) isn't dropped.

```
NEXT|1003
ADDON|Oat Milk|75
ADDON|Mango|75
ITEM|Latte|400|Cat|Coffee|true|Oat Milk,Extra Shot,Vanilla Syrup
ITEM|Cookie|100|None|Bakery|true|
ORDER|1001|READY
LINE|Latte|Meowgantic|2|1150|Oat Milk
LINE|Cookie|One Size|1|100|
```
| Record | Fields |
|---|---|
| `NEXT` | next order number |
| `ADDON` | name, price |
| `ITEM` | name, base price, size set, section, available, allowed add-on names |
| `ORDER` | number, status |
| `LINE` | item name, size, quantity, agreed line price, add-on names (belongs to the `ORDER` above it) |
