# Project Plan — Java Nook
<!-- Filled with /project-plan on Wed Dec 2 (due Mon Nov 30, submitted late). Rule details and reasons: docs/decisions.md. -->

## Requirements → features
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| Configure menu items, prices, sizes, paid add-ons, availability | F1 Menu setup (Staff tab) | Must |
| Build an order with multiple lines + quantities, edit before submit | F2 Order builder (Customer tab) | Must |
| Calculate line prices and total from chosen options | F2 live prices, F3 price rules | Must |
| Reject invalid combinations, nonpositive quantities, unavailable items | F4 Validation | Must |
| Submitted order can't be edited or submitted again | F5 Submit order | Must |
| Later menu-price changes don't change a submitted order's prices | F5 agreed prices | Must |
| Move orders submitted → preparing → ready with documented rules | F6 Order queue | Must |
| Find an order by number, filter queue by status | F6 find + filter | Must |
| View a receipt | F7 Receipt | Must |
| Sales summary: completed count + sales total, ready orders, each once | F8 Sales summary (READY and PICKED_UP count as completed, D33) | Must |
| Save and reopen menu, orders, selections, agreed prices, statuses | F9 Save/load + sample data | Must |
| Data in classes/objects + `ArrayList`s, kept consistent | `Shop` manager class owns the lists (all features) | Must |
| Reject bad input with clear messages | F4 messages shown in pop-up dialogs | Must |

## Rules I decided
- **Size sets (D10, D21):** each menu item uses one size set. Base price = its first size.
  | Size set | Sizes and upcharge | Used by |
  |---|---|---|
  | Cat | Meow +$0, Meowtastic +$0.50, Meowgantic +$1.00 | Coffee, Energy & Refreshers, Holiday Hot Cocoa |
  | Boba | Meow Pop +$0, Meow BOOM! +$1.00 | Boba |
  | Bakery | Mew +$0, Meooww +$1, MRRRR +$2 | not used in the sample menu (D30); staff can still pick it |
  | Bowl | Mew +$0, Meooww +$1, MRRRR +$2, Mew Family +$4 | Fruit Bowls |
  | None | one size, base price | Hot Chocolate Bomb, all Bakery items (D30) |
- **Line price (D4):** (base price + size upcharge + add-on prices) × quantity. Add-ons have one flat price.
  Example: 2 Meowgantic Meottes ($4.00) with oat milk ($0.75) = (4.00 + 1.00 + 0.75) × 2 = **$11.50**.
- **Invalid combination (D3, D10):** the size must be in the item's size set. Each menu item lists its allowed
  add-ons; a not-allowed add-on is rejected, and so is the same add-on twice on one line. Bakery items allow no add-ons.
- **Build your Meow Pop (D12, D25):** a Boba item ($6.99, Boba sizes, popping boba $0.75 each). The customer must pick a base: **Fruit Mix**, **Lemonade** (then Strawberry or Regular), or **Tea** (then Green or Black). The base never changes the price. The base shows on the order line and receipt, e.g. "Meow BOOM! Build your Meow Pop (Green Tea)".
  Holiday Hot Cocoa toppings are add-ons at $0.50 each.
- **Holiday menu (D11):** Holiday items are normal items; staff mark them available in Nov and unavailable in Feb.
- **Statuses (D5):** DRAFT → SUBMITTED → PREPARING → READY. One step forward at a time. No skipping, no going
  back, no cancel. Only a DRAFT can be edited or submitted.
- **Order numbers (D6):** given at submit, start at 1001, go up by one, never reused (even after reopen).
- **Agreed prices (D7):** drafts show current menu prices. At submit, prices are copied and locked. Submit is
  rejected if any line's item is unavailable.
- **No deleting menu items (D8):** staff mark items unavailable instead.
- **Limits:** quantity 1–20. Menu item base prices more than $0 and at most $50. Add-on prices $0.50 to $7.00 (D20). Menu item and add-on names
  must be filled in and unique, ignoring capitals. An order with no lines can't be submitted.
- **Sales summary:** counts only completed orders (READY, or PICKED_UP after F10). Total = sum of their agreed order totals, each order once.
- **Saving:** the app loads `data/` at startup. It saves when you click **Save** and when you close the window.

## Starting menu (goes in the sample data file)
<!-- Names picked by Claude at Jasper's request. Holiday Hot Cocoa $3.50 confirmed by Jasper. -->
| Section | Items (base price) | Size set | Allowed add-ons |
|---|---|---|---|
| Coffee | Meotte $4.00, Meowpuccino $4.00, Meowcha $4.50, Meowcano $3.00 | Cat | Oat Milk $0.75, Extra Shot $1.00, Vanilla Syrup $0.50 |
| Energy & Refreshers | Berry Blast Energy, Citrus Zing Energy, Strawberry Lemonade Refresher, Mango Dragonfruit Refresher (all $6.99) | Cat | none |
| Bakery | Cinnamon Swirl Muffin $3.50, Blueberry Muffin $3.50, Banana Muffin $3.50, Muffin Top $1.50, Mini Cake $2.00, Cookie $1.00, Donut $2.00 (all one size, D30) | None | none |
| Fruit Bowls | Mixed Fruit Bowl $3.00 ($3 / $4 / $5 / $7) | Bowl | none |
| Boba | Classic Milk Tea, Taro Milk Tea, Brown Sugar Milk Tea, Matcha Milk Tea, Mango Green Tea, Build your Meow Pop (all $6.99) | Boba | Popping boba $0.75 each: Strawberry, Mango, Lychee, Passion Fruit, Blueberry |
| Holiday (Nov–Feb) | Holiday Hot Cocoa $3.50 | Cat | Toppings $0.50 each: Marshmallows, Cinnamon, Candy Cane Stick, Chocolate Chips, Powdered Sugar |
| Holiday (limited offer) | Hot Chocolate Bomb $10.99 | None | none |

## Features by priority
### Must (needed for requirements)
- [x] **F1 Menu setup:** add menu item (name, base price, size set, available), add add-on (name, price),
      choose allowed add-ons per item, change a price, mark available/unavailable
- [x] **F2 Order builder:** add a line (item, size, add-ons, quantity, and a base for Build your Meow Pop), edit a line, remove a line,
      see line prices and order total update
- [x] **F3 Price rules:** size upcharge, add-ons, quantity, order total
- [x] **F4 Validation:** all the rules and limits above, each with a clear message
- [x] **F5 Submit order:** lock agreed prices, give a number, block edits and a second submit
- [x] **F6 Order queue:** list submitted orders, advance status one step, filter by status, find by number
- [x] **F7 Receipt:** order number, status, each line (item, size, add-ons, quantity, price), total
- [x] **F8 Sales summary:** READY order count and sales total
- [x] **F9 Save/load:** menu, add-ons, orders, lines, agreed prices, statuses, customer names (D31), next order number,
      plus a sample data file in `data/`
### Should (makes it good)
- [x] Clear message if a save file is missing or a line is broken (start with what loaded, don't crash)
- [x] Queue shows the oldest orders first, so staff make them in order
- [x] Menu sections (D13): each item has a section, and the menu is grouped by it
- [x] **F10 Pickup counter (D33):** staff Pickup tab: click a READY order, then a waiting customer (name + order number on their ticket). Wrong match: "This isn't mine! 😠". Right match: "Thank you!" then "No problem! Please come again!", and the order becomes PICKED_UP. Build after F8 and F9
- [x] **F11 Choose your role (D36):** a main menu welcomes the player to Java Nook and asks "Play as Customer" or "Play as Staff"; a ← Main menu button goes back to it, so every feature can still be tested
- [ ] **F12 Timed staff shift (D36):** as Staff, computer customers arrive every few seconds with realistic orders (made with the same `Shop` rules); a countdown clock and a score at the end
- [ ] **F13 Computer staff (D36):** as Customer, the computer plays the staff: your order moves SUBMITTED → PREPARING → READY by itself, then you are called to pick it up
### Could (stretch)
- [ ] Best-selling item in the sales summary (my proposal's stretch goal)
- [ ] Staff can cancel a SUBMITTED order (cancelled orders don't count in sales)
- [x] Cozy brown boba + cat theme (D37): bubbly main menu with seven kittens running around, and two kittens chasing each other across the Customer and Staff screens now and then (Jasper's idea, Dec 9)

## Build order
| When | Build | Done? |
|---|---|---|
| by Mon Nov 30 (late, finishing Dec 2–3) | Plan, class design, clickable HTML prototype → tag `plan-design-prototype` | ☐ |
| Thu Dec 3 – Fri Dec 4 | Model classes + rules + tests: menu items, add-ons, order lines, prices, validation, submit, statuses (F1–F6 model parts) | ☐ |
| Sat Dec 5 | Swing window with two tabs: Customer order builder (F2), Staff menu setup (F1) | ☐ |
| Sun Dec 6 | Staff queue + find/filter (F6), receipt (F7), sales summary (F8) | ☐ |
| Mon Dec 7 (feature freeze) | Save/load + sample data (F9). Test from a fresh download of the repo | ☐ |
| Tue Dec 8 – Wed Dec 9 (before class) | Bug fixes, concept map, write-up, slides, demo practice. Tag `final` | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Already behind (plan was due Nov 30) | Musts only until Dec 7. Stretch goals only if everything else works |
| Swing is new to me | Claude writes the UI code. I use `/explain-it` on each panel so I can answer Q&A |
| Save/load bugs lose data | Write a save → load round-trip test. Keep the sample file in Git so it's easy to restore |
| App doesn't run from a fresh download | Clone the repo into a new folder and run `bash run.sh` on Dec 7 |
| Menu grew a lot (6 sections, 4 size sets) | Menu content lives in the sample data file, not in code. Only size sets are new code |
| Running out of Claude usage | One feature per chat, `/checkpoint` + `/clear` after each one |

## Manual test checklist
| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | Staff: add menu item "Chai", $3.50, has sizes, allow oat milk | Chai shows on the menu with oat milk allowed | ☐ |
| 2 | Staff: add a menu item named "meotte" when "Meotte" exists | Error: name already used | ☐ |
| 3 | Staff: add an add-on with price $0.25 or $8.00; change Oat Milk to $7.50 | Error: add-on price must be from $0.50 to $7.00 | ☐ |
| 4 | Customer: add 2 Meowgantic Meottes ($4.00) with oat milk ($0.75) | Line price $11.50, total $11.50 | ☐ |
| 5 | Customer: add a second line, 1 Blueberry Muffin; then change the meotte quantity to 1 | Total updates after each change | ☐ |
| 6 | Customer: set quantity to 0, or to 21 | Error: quantity must be 1–20 | ☐ |
| 7 | Customer: add Marshmallows to a Meotte (not allowed) | Error: that add-on isn't allowed on this item | ☐ |
| 8 | Customer: order a Banana Muffin in Meowgantic, or a Cookie in Mew, or a Meotte in Meow BOOM! | Error: that size isn't offered for this item | ☐ |
| 8b | Customer: 1 Meow BOOM! Taro Milk Tea + Mango and Lychee popping boba; 1 Mew Family Mixed Fruit Bowl | $7.99 + $1.50 = $9.49; bowl $7.00 | ☐ |
| 8c | Customer: Holiday Hot Cocoa (Meow) + Marshmallows + Candy Cane Stick | $3.50 + $1.00 = $4.50 | ☐ |
| 8e | Customer: pick Build your Meow Pop; choose Tea → Green, Meow Pop, + Lychee. Then try adding it with no base | $6.99 + $0.75 = $7.74, line says "Green Tea". No base: error "pick a base for your Meow Pop" | ☐ |
| 8d | Staff: mark Holiday Hot Cocoa unavailable ("end of season") | Customer can't add it to a new order | ☐ |
| 9 | Staff marks Meotte unavailable; customer tries to submit a draft with a meotte | Submit rejected, message names Meotte | ☐ |
| 10 | Customer: submit an empty order | Error: add at least one line | ☐ |
| 11 | Customer: submit a valid order | Gets order number (1001 first), can't be edited, Submit is disabled | ☐ |
| 12 | Staff: raise the Meotte price after order 1001 was submitted | Order 1001's receipt still shows the old price and total | ☐ |
| 13 | Staff: advance order 1001 three times | SUBMITTED → PREPARING → READY. A READY order can't advance further | ☐ |
| 14 | Staff: filter by PREPARING; find order 1001; find order 9999 | Filter shows only PREPARING orders. 1001 is found. 9999 gives "no order with that number" | ☐ |
| 15 | Staff: open order 1001's receipt | Shows number, status, each line with size/add-ons/qty/price, and total | ☐ |
| 16 | Move two orders to READY, leave one PREPARING; open the sales summary | Count = 2, total = those two orders' totals only. Viewing it twice doesn't double anything | ✅ |
| 17 | Close the app and reopen it; submit a new order | Menu, orders, prices, statuses all back. New order gets the next number (not reused) | ☐ |
| 18 | Fresh download: run `bash run.sh` | App opens with the sample menu and sample orders | ☐ |
| 19 | Staff: advance order 1002 to READY. Pickup tab: give order 1001 to Ana, then to Jasper | Ana: "This isn't mine!" + angry face. Jasper: "Thank you!", staff "No problem! Please come again!"; 1001 leaves the Pickup tab, queue shows PICKED_UP, sales summary still counts it | ☐ |
