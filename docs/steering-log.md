# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-12-02 — Setup check + proposal
- **Goal:** Confirm my GitHub setup and write my project proposal.
- **What I asked for:** A setup check, a status report on the project, and help choosing and writing the proposal.
- **How I steered / corrected Claude:** I chose food/shops, so the project is the Coffee Shop Order System. Claude suggested the name "Jasper's Java", and I picked my own name, **Java Nook**, instead. After the proposal was written, I came up with cat-themed cup sizes on my own (**Meow / Meowtastic / Meowgantic**) and had Claude add them. I accepted Claude's two-tab layout (D1), its demo story, and the "best-selling drink" stretch goal.
- **What I learned:** I'm behind schedule (the proposal was due Nov 25, and the plan, design, and prototype were due Nov 30), so I have to build the Must features first.
- **Next:** `/project-plan`, then class design and the UI prototype.

## 2026-12-02 — Project plan
- **Goal:** Turn my proposal into docs/02-project-plan.md with rules, priorities, build order, and tests.
- **What I asked for:** A project plan for Java Nook; then a much bigger menu.
- **How I steered / corrected Claude:** I accepted Claude's recommended rules for prices, add-ons, statuses,
  order numbers, locked prices, and input limits (D2–D8). Claude's plan was drinks only. I asked whether I could
  sell muffins and cookies too, which added food with no sizes (D9). Then I expanded the menu myself: mini cakes,
  donuts, muffin tops, fruit bowls with 4 sizes (incl. Family), energy drinks/refreshers, boba with my own size
  names (Meow Pop / Meow BOOM!), build-your-boba, a Christmas holiday menu (Nov–Feb) with $0.50 cocoa toppings,
  and a $10.99 hot chocolate bomb. Because fruit bowls and boba broke the "3 cat sizes for everything" rule,
  we switched to four size sets (D10). I chose the simpler options Claude offered to fit the deadline: staff turn
  the holiday menu on/off instead of using dates (D11), and popping boba flavors are add-ons (D12). Menu sections
  are a Should (D13). I let Claude pick item names, set Holiday Hot Cocoa at $3.50, and added three muffin
  flavors (Cinnamon Swirl, Blueberry, Banana).
- **What I learned:** Requirements leave rules open, and I have to decide them (and write down why). New menu
  items are just data, but a new kind of rule (like different size sets) means new code, so it costs time.
- **Next:** /class-design, then /ui-prototype, then tag plan-design-prototype.

## 2026-12-07 — Class design
- **Goal:** Write docs/03-class-design.md: classes, fields, methods, where each rule lives, and the save file format.
- **What I asked for:** The class design (/class-design).
- **How I steered / corrected Claude:** Claude drafted 7 model classes with `Shop` as the manager, then asked me
  4 design questions. I accepted all four recommendations: money as int cents (D14), rule methods return an error
  message String because I haven't learned exceptions (D15), only the final line price is locked at submit (D16),
  and one save file where the unsubmitted draft isn't saved (D17). I didn't change Claude's class list. Claude
  also added a `Money` helper class, split the Staff tab into two panels, and named the no-size option "One Size".
- **What I learned:** `double` can't store money exactly, so `int` cents avoids rounding errors. A manager
  class (`Shop`) owns all the lists and checks every rule, and the UI only shows its messages.
- **Next:** Build the model classes and tests with /build-feature (behind schedule: Musts only).

## 2026-12-09 — F1 Menu setup
- **Goal:** Build the menu model (items, add-ons, sizes, prices) and the Staff → Menu Setup screen.
- **What I asked for:** All of F1 in one chat, then many screen changes after trying it.
- **How I steered / corrected Claude:** I wanted the menu already in the boxes instead of typing it, so I picked
  loading it from `data/shop.txt` early (D19). I asked for a separate Holiday box, a smaller Add-ons box, and later
  one box per menu section so you can see Mango Dragonfruit Refresher is a refresher (D24). I set a new rule: add-ons
  cost $0.50–$7.00 (D20). I designed cat food sizes **Mew / Meooww / MRRRR** for bakery and fruit bowls, picked
  +$0/$1/$2 over Claude's suggestion of +$0/$0.50/$1, then brought back the Family bowl as **Mew Family** (D21). I asked
  for a Sizes box, then had Claude remove the sizes line under "Add menu item". I added a "Mark limited" button (label
  only, D22) and add-on kinds: coffee extra / popping boba / drink topping (D23). I renamed the coffees **Meotte,
  Meowpuccino, Meowcha, Meowcano**. I designed **Build your Meow Pop**: Fruit Mix, Lemonade (Strawberry/Regular), or
  Tea (Green/Black), all $6.99, with the picker waiting for F2 (D25). I asked for a cozy brown theme with three
  playing cats; when Claude pointed out my deadline is today and F2–F9 aren't built, I chose to put it off and talk
  to my instructor.
- **What I learned:** Menu content lives in the data file, so renaming drinks needed no Java. A new rule (like add-on
  price limits or limited items) means changing the model, the save file, and a test, not just the screen.
- **Next:** Talk to my instructor about the deadline. Then F2: order builder with the Meow Pop base picker.

## 2026-12-09 — F2 Order builder (+ F3 price rules)
- **Goal:** Let customers build an order: lines with item, size, Meow Pop base, add-ons and quantity; live prices and total.
- **What I asked for:** F2. When editing a line, I chose that everything can change (D26).
- **How I steered / corrected Claude:** After trying it, I asked for a real **menu board** instead of an item drop-down,
  in a warm cozy brown color, with each drink's plain name shown, e.g. "Meotte (Latte)" (D27; I approved Claude's
  descriptions). I asked to **show all add-ons** to customers and make the **quantity** easy to see (checkboxes and a
  big −/+ "How many?" strip). Then I redesigned ordering: I **removed the "Build a line" box**. Now you click an item,
  choose its options in a pop-up, then pick **"Add another item" or "Continue to checkout"** (D28). I agreed to keep
  add-ons and the base in the pop-up because the requirements need them, and that checkout only shows the order until F5.
  I asked for a staff submit/save button. Claude explained that changes already reach the customer menu because both
  tabs share one `Shop`, so we added a **Save menu** button instead (part of F9). I added Almond Milk and Caramel Syrup
  add-ons from the Staff screen and chose to keep them in the sample menu. Claude warned me about the deadline and the
  unfinished Musts more than once.
- **What I learned:** Rules live in `Shop` (`checkLine`), so the screen can change completely without touching the
  tests. Both tabs share one `Shop` object, so there's no need to "send" changes; saving writes them to the file.
- **Next:** F5 Submit (makes checkout real), then F6–F9.

## 2026-12-09 — F4 Validation + F5 Submit order
- **Goal:** Prove the order rules work (F4) and make checkout real: submit, order number, locked prices (F5).
- **What I asked for:** Build F4. When Claude showed that F4's rules were already in `Shop.checkLine`, I told it to
  **fold F4 into F5** (D29).
- **How I steered / corrected Claude:** I added a **"← Back to menu (add more items)"** button at checkout, so
  customers can add another item to their ticket, and accepted keeping the menu on screen during checkout. After
  trying the app, I made the **muffins one size** (including Muffin Top), then **all bakery items** (D30). I asked
  when we'd start the cat theme; Claude reminded me today is the final deadline and F6–F9 aren't built, so I chose
  to finish the Musts first.
- **What I learned:** Prices lock at submit with `lockPrice()`. The order of the two lines matters: if `locked` were
  set first, `getLinePrice()` would return `agreedLinePrice`, still at its starting value of 0. Changing size sets
  was only a data-file change, because the rules read the size set from each item.
- **Next:** F6 queue, F7 receipt, F8 sales summary, then F9 save/load and the final write-up.

## 2026-12-09 — F6 Order queue (+ customer names, receipt-style order)
- **Goal:** Staff can see submitted orders, filter by status, find one by number, and advance it one step.
- **What I asked for:** F6, with the queue refreshing by itself when the tab opens (instead of a Refresh button).
- **How I steered / corrected Claude:** After trying it, I asked for the queue to **list what each customer ordered**
  and for the app to **ask for the customer's name at submit**, submitting only after the name is given (D31).
  I picked layout A (tall rows with the lines underneath) and agreed to a 20-character name limit. Then I reworked
  the Customer screen several times: a smaller menu so it all fits, the order at the bottom, the add-ons right
  above the order, the order styled **like a receipt**, then moved back to the right as a **slim receipt**,
  then made it a **small box like a window inside the window**.
- **What I learned:** Rules (name check, one-step status) live in `Shop`, so I could change the layout many times
  without touching tests. `BorderLayout` regions (NORTH/SOUTH/EAST/CENTER) decide where parts go and whether they stretch.
- **Next:** F7 receipt, F8 sales summary, F9 save/load (must save customer names now).

## 2026-12-09 — F7 Receipt (+ customer receipt, planned F10 Pickup counter)
- **Goal:** Show a receipt with the order number, status, each line and the total, and prove a submitted order keeps its prices.
- **What I asked for:** F7, and I asked for **customers to see the receipt too**. After submitting, it says
  "Order submitted for (name)!" and then "Don't forget your receipt!" (D32).
- **How I steered / corrected Claude:** Claude suggested a staff-only receipt to keep the feature small; I widened it to
  customers. After trying the app, I came up with a **Pickup counter**: staff match a READY order to the right customer,
  and the customer reacts with "This isn't mine! 😠" or "Thank you!". Claude pointed out that F8 and F9 are unfinished
  Musts, so I chose to build them first and add the pickup as a Should (F10), with a new PICKED_UP status and order
  numbers on customer tickets (D33). While testing I also changed the sample menu (Donut $1.50, Holiday Hot Cocoa
  limited, new Candy Couture item) and kept those changes.
- **What I learned:** I asked Claude to explain locked prices: at submit, `lockPrice()` saves the price in
  `agreedLinePrice` and sets `locked`, and from then on `getLinePrice()` returns the saved price, so raising a menu price
  later doesn't change an old receipt. One `getReceiptText()` method feeds both screens, so they always match.
- **Next:** F8 sales summary, F9 save/load, then F10 pickup counter.

## 2026-12-09 — F8 Sales summary
- **Goal:** Staff can see how many orders are completed (READY) and the sales total, each order counted once.
- **What I asked for:** F8 as planned: a Sales summary button in the staff Order Queue.
- **How I steered / corrected Claude:** I approved Claude's plan as written. Claude found an old failing test
  (the sample menu has 25 items since I added Candy Couture; the test still said 24) and updated it.
  I ran the app myself and checked manual test #16: count 2, total matched, same on the second click.
- **What I learned:** `getSalesTotal()` can't double count because `total` is a local variable that starts
  at 0 on every call, and the method only reads the orders. If the total were a field that grew on each
  click, it would double.
- **Next:** F9 save/load, then F10 pickup counter.

## 2026-12-09 — F9 Save/load, F10 Pickup counter, F11 main menu + kittens
- **Goal:** Save and reopen everything; staff hand READY orders to the right customer; make the app feel like a game.
- **What I asked for:** F9 save/load (I agreed to save the Meow Pop base on each line and to save automatically on close, D34). F10 pickup counter as planned in D33. Then a timed game where the computer makes customer orders and I play the staff.
- **How I steered / corrected Claude:**
  - For the waiting-customer list, I picked sorting A to Z instead of the same order as the READY list, so staff have to read the ticket number (D35).
  - Claude warned that computer-only customers would drop the required order builder, so I changed my idea: **the player chooses to be Customer or Staff** (D36). The timed staff shift (F12) and computer staff (F13) are saved for later.
  - I asked for a **main menu that welcomes the player to Java Nook**, then for it to look **more bubbly** with a **darker brown** and **kittens running around**. After that I asked for **more cats** (seven now), plus kittens that **chase each other across the Customer and Staff screens now and then** (D37).
  - At checkpoint I had the sample orders reset to READY / PREPARING / SUBMITTED, so the instructor has orders to test.
- **What I learned:** The pickup matching rule lives in `Shop.pickUp`, so it is tested without the GUI. The queue's Advance button stops at READY because `getNextStatus()` returns `""` for READY. One `Kitten` class plus an `ArrayList` means adding cats is just more `kittens.add(...)` lines.
- **Next:** confirm the final deadline; then the concept map, write-up and demo prep, or F12 (timed staff shift) if there's time.
