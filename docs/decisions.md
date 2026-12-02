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
