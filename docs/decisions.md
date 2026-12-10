# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: One app window with two tabs (Customer and Staff)
**Decided:** Java Nook is one window with two tabs. Customer builds orders. Staff sets up the menu, moves orders through the queue, and sees sales.
**Why:** The requirements allow customer and staff panels in the same app, and two tabs means less Swing code, which matters with a tight deadline.
**Other options:** Three separate panels (Customer, Staff, Owner).

## D2: Size prices are a fixed upcharge on one base price (changed by D10)
**Decided:** Each menu item has one base price (the Meow price). Meowtastic adds $0.50 and Meowgantic adds $1.00, the same for every drink.
**Why:** Fewer fields per menu item and one simple rule that is easy to test and explain.
**Other options:** Three separate prices stored per drink.

## D3: "Invalid combination" means an add-on the drink doesn't allow
**Decided:** Each menu item keeps a list of allowed add-ons. Choosing an add-on not on that list is rejected, and so is choosing the same add-on twice on one drink.
**Why:** One clear rule that is easy to demo. Also limiting sizes per drink would double the validation code.
**Other options:** Allowed sizes per item; both add-ons and sizes.

## D4: Line price formula
**Decided:** Line price = (base price + size upcharge + add-on prices) × quantity. Each add-on has one flat price no matter the size.
**Why:** Simple, testable, and covers "calculate line prices from the chosen options."
**Other options:** Add-on prices that change with size.

## D5: Order status flow, one step forward only
**Decided:** DRAFT → SUBMITTED → PREPARING → READY. Only a DRAFT can be edited or submitted. Staff move an order one step forward at a time; no skipping, no going back, no cancel.
**Why:** Covers every requirement with the least code. Cancel is kept as a stretch goal because time is short.
**Other options:** Allow staff to cancel a SUBMITTED order.

## D6: Order numbers are given at submit
**Decided:** An order gets its number when it is submitted, starting at 1001 and going up by one. Numbers are never reused, even after save and reopen. A draft has no number.
**Why:** Staff only look up submitted orders, and abandoned drafts don't leave gaps.
**Other options:** Give the number when the draft is created.

## D7: Prices are locked in at submit ("agreed prices")
**Decided:** A draft always shows current menu prices. When the order is submitted, each line's prices are copied and locked, so later menu changes don't affect it. Submitting is rejected if any line's menu item is unavailable.
**Why:** Matches the requirement exactly (submitted orders keep their prices) and also covers unavailable items.
**Other options:** Lock the price when the line is added to the draft.

## D8: Menu items are never deleted, only marked unavailable
**Decided:** Staff can't delete a menu item; they mark it unavailable (and can make it available again).
**Why:** Old orders still point to the item, so no order can ever point to a deleted drink, with no extra checks.
**Other options:** Allow delete only when no order uses the item.

## D9: Food items (muffins, cookies) with no sizes (changed by D10)
**Decided:** The menu can include food. Each menu item has a yes/no `hasSizes`: drinks are yes, food is no. A food line must be Meow (base price only); choosing a bigger size is rejected. Food gets an empty allowed add-ons list, so D3 already blocks add-ons on it.
**Why:** Makes the shop feel real and adds a clear validation rule for "invalid combinations" at small cost (one field, one rule).
**Other options:** Food as a stretch goal; drinks only.

## D10: Size sets (replaces the cat-sizes-for-everything part of D2 and `hasSizes` from D9)
**Decided:** Each menu item uses one of four fixed size sets. Each set lists its sizes and their upcharge on the base price:
Cat (Meow +$0, Meowtastic +$0.50, Meowgantic +$1.00), Boba (Meow Pop +$0, Meow BOOM! +$1.00),
Bowl (Small +$0, Medium +$1, Large +$2, Family +$4), None (one size at base price). An order line's size must be in its item's set.
**Why:** The menu grew to include fruit bowls (4 sizes) and boba (2 sizes). Four fixed sets keep it one testable rule.
**Other options:** Staff type in sizes per item (too much UI for the deadline); each size as its own menu item (clunky).

## D11: Holiday menu is switched on and off by staff
**Decided:** Holiday items (Nov–Feb) are normal menu items in the Holiday section. Staff mark them available in November and unavailable in February.
**Why:** Reuses the availability rule with no new code. Reading today's date needs Java date classes and is hard to demo.
**Other options:** The app turns them on and off by the date automatically.

## D12: Build your boba = boba base + popping boba add-ons
**Decided:** The 5 boba drinks are the bases. Popping boba flavors are add-ons at $0.75 each, allowed on every boba drink. Hot cocoa toppings work the same way at $0.50 each.
**Why:** Gives "build your own" with no new rule; one add-on rule covers boba and holiday toppings.
**Other options:** A separate builder that requires exactly one base flavor (new rule, stretch).

## D13: Menu sections (Should)
**Decided:** Each menu item has a section (Coffee, Energy & Refreshers, Bakery, Fruit Bowls, Boba, Holiday) and the menu is grouped by it. Built after the Musts.
**Why:** The menu is big now, and grouping makes it readable, but no requirement needs it.
**Other options:** Must from the start; one long list.

## D14: Money is stored as int cents
**Decided:** Every price and total is an `int` number of cents (Latte = 400). It is shown as `$4.00` only on screen, by `Money.format`.
**Why:** `double` can't store some decimals exactly (0.1 + 0.2 = 0.30000000000000004), so totals could be off by a cent. `int` math is always exact.
**Other options:** `double` dollars rounded for display.

## D15: Rule-checking methods return an error message String
**Decided:** Methods in `Shop` that can break a rule return a `String`: `""` means it worked, anything else is the message the UI shows in a pop-up.
**Why:** We haven't learned exceptions. This keeps each rule in one place (the model) and the message comes back with it.
**Other options:** Return `boolean` and have the UI re-check to build a message (would copy rules into the UI).

## D16: Only the final line price is locked at submit
**Decided:** At submit, each `OrderLine` copies its current line price into `agreedLinePrice` and is marked locked. After that it always uses the agreed price.
**Why:** One field, one rule. It also covers add-on price changes after submit.
**Other options:** Lock base price, upcharge and each add-on price separately.

## D17: One save file; the draft is not saved
**Decided:** Everything is saved in `data/shop.txt`, one record per line, starting with its type (`NEXT`, `ADDON`, `ITEM`, `ORDER`, `LINE`). Submitted orders are saved; an unsubmitted draft is not (the app starts with a new empty order).
**Why:** An order's lines sit right under it, so loading is one loop. Submitted orders cover the save requirement.
**Other options:** Also save the draft; separate files per kind of record.

## D18: Menu items and add-ons share one set of names
**Decided:** A new menu item or add-on is rejected if *any* item or add-on already has that name (ignoring capitals). Made by Claude while building F1; Jasper to confirm.
**Why:** `Shop.findMenuItem` / `findAddOn` look things up by name, and the save file stores names. One name meaning one thing avoids mix-ups (e.g. a "Mango" add-on and a "Mango" item).
**Other options:** Check item names only against items and add-on names only against add-ons.

## D19: Load the starting menu during F1 (part of F9 moved earlier)
**Decided:** `ShopFile` saves and loads `ADDON` and `ITEM` records now, and `data/shop.txt` ships with the full starting menu, so the Menu Setup boxes are filled when the app opens. `NEXT`, `ORDER` and `LINE` records, the Save button and saving on close stay in F9. The Menu Setup screen shows Holiday items in their own smaller "Holiday menu" box.
**Why:** Jasper wanted to see the menu in the boxes without typing it in. Loading from the file keeps the menu content out of the code, as the plan says.
**Other options:** Put the menu in Java code for now (deleted later), or wait until F9.

## D20: Add-on prices are $0.50 to $7.00
**Decided:** An add-on's price must be from $0.50 to $7.00, both when it is added and when its price is changed. Menu item prices keep the old limit (more than $0, at most $50). Jasper's rule, set while trying F1.
**Why:** Add-ons are small extras; this stops typos like $75.00 instead of $0.75.
**Other options:** Keep one limit ($0–$50) for every price.

## D21: Cat-themed food sizes and a "What is it?" choice
**Decided:** Bakery items get their own size set: Mew +$0, Meooww +$1.00, MRRRR +$2.00 (they used to be one size). Fruit bowls use Mew +$0, Meooww +$1.00, MRRRR +$2.00, Mew Family +$4.00. In Staff → Add menu item, the "Size set" drop-down became "What is it?" (Drink, Boba drink, Bakery, Fruit bowl, One size). (The sizes line under the form was later removed at Jasper's request; the Sizes box lists every size.) Jasper's design; upcharges chosen by Jasper; Mew Family kept the old Family +$4.00.
**Why:** Staff think "what is this item?", not "which size set?", and the cat names match the drink sizes.
**Other options:** Same upcharges as drinks (+$0 / +$0.50 / +$1.00); only two choices (Drink, Food).

## D22: "Limited" is a label on a menu item
**Decided:** Staff can mark a menu item limited or not limited with a "Mark limited / not limited" button. A limited item shows "(limited)" in the menu lists but can still be ordered normally. Saved as a new `ITEM` field after `available`. Hot Chocolate Bomb starts limited. Jasper's choice.
**Why:** Shows special offers clearly without new ordering rules.
**Other options:** Limited quantity (a count that goes down with each order; at 0 it can't be ordered).

## D23: Add-ons have a kind
**Decided:** Every add-on has a kind: Coffee extra (Oat Milk, Extra Shot, Vanilla Syrup), Popping boba (the five flavors) or Topping (the five cocoa toppings). Staff pick the kind when adding an add-on, and the Menu Setup screen shows add-ons in three boxes: Coffee extras, Popping boba, Drink toppings. Saved as a new `ADDON` field. Jasper's choice.
**Why:** Names like "Mango" or "Cinnamon" don't say what they are. The customer screen (F2) can reuse the kind.
**Other options:** Rename the add-ons (e.g. "Mango Popping Boba") with no code change.

## D24: Menu Setup shows one box per menu section
**Decided:** The Menu Setup screen shows menu items in six small boxes, one per section (Coffee, Energy & Refreshers, Bakery, Fruit Bowls, Boba, Holiday), instead of one "Menu items" box plus a "Holiday menu" box (replaces the layout part of D19). Jasper's request.
**Why:** Staff can see which section each item is in at a glance (e.g. Mango Dragonfruit Refresher is under Energy & Refreshers). Matches the menu sections idea (D13).
**Other options:** One list with the section written before each item's name; tabs per section.

## D25: Build your Meow Pop has a base choice
**Decided:** "Build your Meow Pop" is a Boba item ($6.99, Boba sizes, any popping boba at $0.75 each). When ordering, the customer must pick a base: Fruit Mix, Lemonade (Strawberry or Regular), or Tea (Green or Black). The base never changes the price and shows on the order line and receipt. The item was added to the sample menu during F1; the base picker, `BobaBase` helper, `MenuItem.needsBase` and `OrderLine.base` are built with the customer order screen in F2. Jasper's design and price choice. This makes D12's "build your boba" concrete.
**Why:** One menu item with choices keeps the Boba box short, instead of five separate "build your own" items.
**Other options:** Five separate items (Green Tea Meow Pop, ...); bases that cost different amounts; build the picker in F1 on the staff screen.

## D26: Editing an order line can change everything
**Decided:** On the Customer tab, clicking a line copies its choices (item, size, base, add-ons, quantity) into the form. "Update selected line" replaces the whole line, so any part can change, even the item. `Shop.editLine` runs the same checks as `addLine`. Jasper's choice, while building F2.
**Why:** Simpler: an edit is just "check the new line, then swap it in". The customer doesn't need to remove and re-add a line to change the item.
**Other options:** Edit only size, add-ons and quantity (item locked once the line is added).

## D27: Menu items show what they really are, on a cozy menu board
**Decided:** Every menu item can have a plain name (`MenuItem.description`), shown in brackets: "Meotte (Latte)", "Meowpuccino (Cappuccino)", "Meowcha (Mocha)", "Meowcano (Americano)", "Build your Meow Pop (Pick-your-base popping boba drink)", "Hot Chocolate Bomb (Cocoa bomb that melts in hot milk)". Items whose name already says it (Blueberry Muffin) have none. Staff can type one in the new "Plain name (e.g. Latte)" box; it is saved as a new `ITEM` field. The Customer tab's item drop-down became a menu board (one card per section, a button per item, unavailable items greyed out) in warm brown colors. Jasper's request after trying F2; descriptions suggested by Claude and approved by Jasper. On an order line a Meow Pop's base replaces the description in brackets.
**Why:** Customers won't know what a "Meowcano" is, and a menu board is easier to read than a drop-down. The full cat theme and banner stay a Could for after the Musts.
**Other options:** Put the real drink name into the item's name ("Meotte Latte"); keep the drop-down and only add descriptions.

## D28: Order through a pop-up, then "add another or checkout"
**Decided:** The Customer tab has no "Build a line" form. Clicking a menu item opens a pop-up (`ItemDialog`) for its size (hidden for one-size items), base (Meow Pop only), add-ons and quantity. After "Add to order" the app asks "Add another item" or "Continue to checkout". Clicking a line in the order reopens the pop-up with Update and Remove. In the pop-up the item itself can't change, so to swap items the customer removes the line and adds the new item (this narrows D26 in the UI; `Shop.editLine` still accepts any change). Until F5, checkout only retitles the order box "Checkout: please check your order"; F5 adds the real Submit there. Jasper's design, Dec 9; add-ons and base kept in the pop-up because the requirements need them.
**Why:** Feels like ordering at a real kiosk: pick, choose, then decide what's next. The menu board gets the space.
**Other options:** Keep the form beside the menu; a separate checkout screen.

## D29: Fold F4 Validation into F5 Submit; "Back to menu" at checkout
**Decided:** The line rules for F4 were already built into `Shop.checkLine` during F1–F2, so F4 only added tests (wrong size, unavailable item) and was built together with F5. The two submit rules (no empty order, no unavailable item) live in `Shop.submitDraft`. At checkout the order box shows **Submit order** and **← Back to menu (add more items)**. Going back keeps every line on the ticket. The menu stays on screen during checkout. After a submit, the customer sees their order number and gets a fresh, empty order, so the submitted order can't be edited or submitted again. Jasper's choice, Dec 9.
**Why:** No point in a separate F4 step when the code already existed. Customers often remember one more item at checkout.
**Other options:** Keep F4 as its own step; hide the menu during checkout.

## D30: Bakery items are one size
**Decided:** Every Bakery item (the three muffins, Muffin Top, Mini Cake, Cookie, Donut) uses the **None** size set (one size, base price). Only the sample data changed; no code. The Bakery size set (Mew / Meooww / MRRRR) stays in `SizeSet` so staff can still pick it for a new item. Jasper's choice, Dec 9 (first muffins only, then all bakery items).
**Why:** Baked goods come in one size, so a size choice for them is confusing.
**Other options:** Keep the Bakery sizes; remove the Bakery size set from the code (more changes, and staff lose the option).

## D31: Ask for the customer's name at submit; queue shows each order's lines
**Decided:** When the customer presses **Submit order**, a pop-up asks "What name should we call when your order is ready?". Cancel submits nothing. The name is trimmed and must be filled in, at most 20 characters (`Shop.MAX_NAME_LENGTH`), with no `|` (the save file's separator). Only after a good name does the order get its number and locked prices. The name is a new `Order.customerName` field and a new last field on the `ORDER` save line (F9). The staff Order Queue shows each order as a tall row: "Order 1001 | Jasper | SUBMITTED | $11.50" in bold, then every line underneath (layout A). Jasper's request after trying F6, Dec 9.
**Why:** Staff need to know who to call and what to make without opening anything; real cafés call out names.
**Other options:** Name optional; ask for the name at the start of the order; one short row per order with the selected order's lines in a box below (layout B).

## D32: Customer sees the receipt right after submitting
**Decided:** The receipt (F7) is one plain-text method, `Order.getReceiptText()`, shown in two places: the staff Order Queue's **Show receipt** button, and the pop-up the customer sees after a successful submit, which says "Order submitted for (name)!" and "Don't forget your receipt!" above the receipt. Jasper's request, Dec 9.
**Why:** The customer should see what they paid for and their order number; one method means both screens always show the same receipt.
**Other options:** Staff-only receipt (the minimum the requirement asks for).

## D33: Pickup counter (F10), with a PICKED_UP status
**Decided:** A new **Should** feature, built after F8 and F9. A staff **Pickup** tab lists READY orders on one side and the waiting customers on the other. Each customer's ticket shows their name and order number, so two people with the same name can be told apart. Staff click an order, then a customer. If they don't match, the customer says "This isn't mine! 😠" (shown as `>:(` if Windows can't draw the emoji). If they match, the customer says "Thank you!", the staff reply "No problem! Please come again!", and the order moves to a new last status, **PICKED_UP**. The matching rule lives in `Shop` so it can be tested. PICKED_UP orders leave the Pickup tab but still count as completed in the sales summary (F8) and are saved like any other status (F9). Jasper's idea, Dec 9.
**Why:** It makes handing over an order part of the app and adds some fun. The new status means orders aren't handed over twice.
**Other options:** Order stays READY after pickup; build it before finishing the F8/F9 Musts (not chosen, because Musts come first).

## D34: Save the Meow Pop base on each order line; save automatically on close
**Decided:** The `LINE` save record gets a new field, **base**, right after size (empty for every item except Build your Meow Pop). The window saves the whole shop (menu, add-ons, orders, next order number) when it is closed; only if saving fails does it ask "Close without saving?". The Menu Setup button is renamed **Save shop**, since it now saves orders too. Saved orders keep the price agreed at submit, even if the menu price changed later. Jasper agreed, Dec 9 (F9).
**Why:** Without the base field, a loaded Meow Pop order would forget which base the customer chose. Saving on close means a forgotten Save click can't lose the day's orders.
**Other options:** Leave base out of the file (the base is lost); ask "Save before closing?" every time.

## D35: Pickup counter lists waiting customers A to Z
**Decided:** On the Pickup tab, the waiting customers (one ticket per READY order) are sorted A to Z by name, while READY orders on the left stay oldest first. The sorting lives in `Shop.getWaitingCustomers`. A READY order only becomes PICKED_UP at the pickup counter; the queue's Advance button still stops at READY. `Shop.getReadyCount` was renamed `getCompletedCount`, since it now counts READY and PICKED_UP orders. Jasper chose this, Dec 9 (F10).
**Why:** If both lists were in the same order, staff could match them without reading the ticket number. Sorting by name makes them check the number, the way a real counter works.
**Other options:** Same order as the READY list (not chosen; the matching would be trivial).

## D36: The player chooses to play as Customer or Staff
**Decided:** The app opens on a start screen that asks "Who do you want to play as?" with **Play as Customer** and **Play as Staff**. Each role's screen has a **Switch role** button back to the start, so the instructor can still reach every required feature (F11). Later, playing as Staff becomes a timed shift with computer customers whose orders go through the same `Shop` rules (F12), and playing as Customer has the computer act as staff, moving your order to READY by itself (F13). Jasper chose this, Dec 9.
**Why:** Jasper wanted the app to feel like a game. Keeping a human Customer role means the required order builder (build, edit, submit) is still used and tested.
**Other options:** Computer makes every order and the player is only staff (not chosen: it would drop the required order builder); keep the two plain tabs.

## D37: Bubbly main menu with running kittens
**Decided:** The main menu gets a darker roast-brown background, a rounded cream card with a big round title font, and puffy pill-shaped buttons. Seven cartoon kittens (ginger, grey, white, peach, smoky blue-grey, cocoa) run around the menu and bounce off the edges. On the Customer and Staff screens, every 20–45 seconds a ginger kitten chases a grey one across the bottom of the window and off the screen. The kittens are drawn with circles and triangles, so there are no image files to ship. Jasper's idea, Dec 9.
**Why:** It makes the app feel cozy and fun, like a cat cafe. Chases are rare and short, and the layer they run on ignores clicks, so they don't get in the way of ordering or staff work.
**Other options:** Kittens in a banner strip at the top of every screen (more distracting); picture files of cats (more files to keep track of).
