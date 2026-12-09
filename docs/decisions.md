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
