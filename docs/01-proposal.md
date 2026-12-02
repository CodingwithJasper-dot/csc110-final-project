# Project Proposal
<!-- Fill with /proposal. Due date: see docs/reference/deliverables.md. Write in your own voice. -->

**Name:** Jasper
**Project:** Coffee Shop Order System
**App name:** Java Nook
**Repo link:** https://github.com/CodingwithJasper-dot/csc110-final-project

## My idea in two sentences
Java Nook is an ordering app for a small coffee shop. Customers build and submit drink orders, and staff
manage the order queue and see how much the shop has sold.

## My twist / theme
My shop is called **Java Nook**. The app has two tabs: a **Customer** tab for building orders and a
**Staff** tab for setting up the menu, moving orders through the queue, and checking sales.
The cup sizes have cat names: **Meow** (small), **Meowtastic** (medium), and **Meowgantic** (large).

## Requirements checklist
- [ ] Configure menu items, prices, sizes, paid add-ons, and availability
- [ ] Build an order with multiple drink lines and quantities, and edit it before submitting
- [ ] Calculate line prices and the order total from the chosen options
- [ ] Reject invalid combinations, nonpositive quantities, and unavailable items
- [ ] A submitted order cannot be edited or submitted again
- [ ] Later menu-price changes do not change a submitted order's agreed prices
- [ ] Move orders through submitted → preparing → ready, following documented rules
- [ ] Find an order by number and filter the queue by status
- [ ] View a receipt
- [ ] Sales summary: completed-order count and sales total (ready orders only, each counted once)
- [ ] Save and reopen the menu, orders, drink selections, agreed prices, and statuses
- [ ] Store data in classes/objects and `ArrayList`s, and keep it consistent when things change
- [ ] Reject bad input with clear messages
- [ ] Ship a sample data file in `data/`

## The 60-second demo I imagine
I build an order for 2 Meowgantic lattes with oat milk, edit it, and submit it. Then I change the latte's price
on the menu and show that the submitted order keeps its old price. On the Staff tab I move the order from
submitted to preparing to ready, and the sales summary goes up. Last, I close the app, reopen it, and
everything is still there.

## One stretch goal (if time allows)
A "best-selling drink" stat in the sales summary.

## My biggest worry
Running out of time. I'm starting late, so I'll build the Must features first and keep extras for last.
