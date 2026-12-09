# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Size**: how big an order line's item is, named by its size set: Meow / Meowtastic / Meowgantic (Cat),
Meow Pop / Meow BOOM! (Boba), Small / Medium / Large / Family (Bowl), or one size (None).
These names are shown everywhere in the app and saved in the data file.
_Avoid_: "small / medium / large" for drinks, "cup type".

**Size Set**: the fixed group of sizes a menu item comes in, with each size's upcharge on the base price:
Cat, Boba, Bowl, or None (see D10).
_Avoid_: "size type", "size category".

**Menu Item**: a drink or food the shop sells, with a name, a base price (its smallest size), whether it is available,
its size set, its section, and its list of allowed add-ons.
_Avoid_: "product", "drink type".

**Section**: the menu group a menu item is shown in: Coffee, Energy & Refreshers, Bakery, Fruit Bowls, Boba, or Holiday.
_Avoid_: "category" (too close to Size Set), "type".

**Add-on**: a paid extra for an item with one flat price, like oat milk, a popping boba flavor, or a holiday cocoa topping.
The app may label holiday add-ons "toppings" on screen, but in code and docs they are add-ons.
_Avoid_: "extra", "modifier".

**Order Line**: one row in an order: a menu item, a size, its add-ons, and a quantity, plus its line price.
_Avoid_: "item" (that means Menu Item), "line item".

**Order**: a customer's group of order lines with a number, a status, and a total.
_Avoid_: "ticket", "cart".

**Status**: where an order is in the queue: DRAFT, SUBMITTED, PREPARING, or READY. Only DRAFT orders can be edited.
_Avoid_: "state", "stage".

**Agreed Price**: the price of an order line, copied and locked when its order is submitted. Later menu changes never change it.
_Avoid_: "saved price", "old price".

**Draft**: the one order the customer is building right now (status DRAFT, no number yet). It becomes a submitted order when the customer clicks Submit, and a new empty draft takes its place.
_Avoid_: "cart", "current order".
