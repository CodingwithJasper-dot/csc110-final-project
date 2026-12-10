import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

// Customer screen: the menu board on the left and the order, as a slim receipt, on the right.
// Clicking a menu item opens an ItemDialog to choose size, add-ons and how many; then the customer adds
// another item or goes to checkout.
// Clicking a line in the order opens the dialog again to change or remove it.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class CustomerPanel extends JPanel {
    private static final String ORDER_TITLE = "Your order (click a line to change it)";
    private static final String CHECKOUT_TITLE = "Checkout: please check your order";
    // How many letters wide one receipt row is; prices end at this column.
    private static final int RECEIPT_WIDTH = 40;
    // Item text longer than this wraps onto the next line, leaving room for the price.
    private static final int ITEM_TEXT_WIDTH = RECEIPT_WIDTH - 9;

    private Shop shop;
    private MenuBoardPanel menuBoard;
    private JPanel orderArea = Theme.panel(new BorderLayout(4, 4));
    // BEYOND CSC110: a "model" holds the rows a list shows; we refill it from the Shop.
    private DefaultListModel<String> lineData = new DefaultListModel<String>();
    private JList<String> lineList = new JList<String>(lineData);
    private JLabel totalLabel = new JLabel("TOTAL  $0.00");
    // While ordering only "Go to checkout" shows; at checkout "Submit order" and "Back to menu" show instead.
    private JButton checkoutButton = Theme.button("Go to checkout");
    private JButton submitButton = Theme.button("Submit order");
    private JButton backButton = Theme.button("← Back to menu (add more items)");

    public CustomerPanel(Shop shop) {
        this.shop = shop;
        this.menuBoard = new MenuBoardPanel(shop, this);
        setLayout(new BorderLayout(4, 4));
        setBackground(Theme.CREAM);
        add(new JScrollPane(menuBoard), BorderLayout.CENTER);
        add(buildOrderArea(), BorderLayout.EAST);
        refresh();
    }

    // Reloads the menu board and the order. MainWindow calls this whenever the Customer screen is shown,
    // so staff changes (new items, prices, availability) show up here.
    public void refresh() {
        menuBoard.refresh();
        refreshOrder();
    }

    // The menu board calls this when the customer clicks an item.
    public void itemClicked(MenuItem item) {
        ItemDialog dialog = new ItemDialog(SwingUtilities.getWindowAncestor(this), shop, item, -1);
        dialog.setVisible(true);
        if (dialog.getResult().equals(ItemDialog.ADDED)) {
            refreshOrder();
            askWhatNext();
        }
    }

    // ---------- Building the screen ----------

    private JPanel buildOrderArea() {
        orderArea.setBorder(Theme.border(ORDER_TITLE));
        // A small box, 350 x 460 pixels, like a till receipt: the lines, then the total and buttons.
        orderArea.setPreferredSize(new Dimension(350, 460));
        lineList.setSelectionBackground(Theme.CARAMEL);
        lineList.setFont(Theme.RECEIPT_FONT);
        lineList.setBackground(Theme.PAPER);
        lineList.setForeground(Theme.ESPRESSO);
        orderArea.add(new JScrollPane(lineList), BorderLayout.CENTER);
        // BEYOND CSC110: a selection listener runs when a line is clicked. getValueIsAdjusting() is true
        // while the mouse button is still down, so we wait for the click to finish.
        lineList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                lineClicked();
            }
        });

        totalLabel.setFont(Theme.RECEIPT_TOTAL_FONT);
        totalLabel.setForeground(Theme.ESPRESSO);
        checkoutButton.setFont(Theme.SECTION_FONT);
        submitButton.setFont(Theme.SECTION_FONT);
        // BEYOND CSC110: each "e -> ..." is a lambda: the code to run when that button is clicked.
        checkoutButton.addActionListener(e -> showCheckout(true));
        submitButton.addActionListener(e -> submitOrder());
        backButton.addActionListener(e -> showCheckout(false));
        JPanel totalAndButtons = Theme.panel(new GridLayout(0, 1, 0, 4));
        totalAndButtons.add(totalLabel);
        totalAndButtons.add(checkoutButton);
        totalAndButtons.add(submitButton);
        totalAndButtons.add(backButton);
        orderArea.add(totalAndButtons, BorderLayout.SOUTH);
        showCheckout(false);
        return placeInCorner(orderArea);
    }

    // Puts the order box at the top of a cream strip with space around it, so it looks like a small
    // window floating inside the big one instead of filling the whole right side.
    private JPanel placeInCorner(JPanel box) {
        JPanel strip = Theme.panel(new BorderLayout());
        strip.setBorder(BorderFactory.createEmptyBorder(12, 4, 12, 12));
        strip.add(box, BorderLayout.NORTH);
        return strip;
    }

    // ---------- After adding, and checkout ----------

    // "Add another item" goes back to the menu; "Continue to checkout" shows the order for checking.
    private void askWhatNext() {
        String[] choices = {"Add another item", "Continue to checkout"};
        int picked = JOptionPane.showOptionDialog(this, "Added to your order! What would you like to do next?",
                "Java Nook", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        showCheckout(picked == 1);
    }

    // Checkout mode retitles the order box and swaps the buttons, so the customer checks their lines and
    // total, then submits or goes back to the menu. Going back keeps every line on the ticket.
    private void showCheckout(boolean checkout) {
        if (checkout) {
            orderArea.setBorder(Theme.border(CHECKOUT_TITLE));
        } else {
            orderArea.setBorder(Theme.border(ORDER_TITLE));
        }
        checkoutButton.setVisible(!checkout);
        submitButton.setVisible(checkout);
        backButton.setVisible(checkout);
        orderArea.revalidate();
        orderArea.repaint();
    }

    // Asks for the customer's name, then asks the Shop to submit the draft. On success, shows a thank-you
    // and the receipt, and starts a fresh order; otherwise shows why it can't be submitted. Cancel submits nothing.
    private void submitOrder() {
        String name = JOptionPane.showInputDialog(this, "What name should we call when your order is ready?",
                "Your name", JOptionPane.QUESTION_MESSAGE);
        if (name == null) {
            return;
        }
        String error = shop.submitDraft(name);
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error, "Can't submit yet", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Order order = shop.getLatestOrder();
        // BEYOND CSC110: giving a pop-up an array shows each thing in it, top to bottom.
        Object[] message = {"Order submitted for " + order.getCustomerName() + "!",
                "Don't forget your receipt!", Theme.receipt(order.getReceiptText())};
        JOptionPane.showMessageDialog(this, message, "Order submitted", JOptionPane.INFORMATION_MESSAGE);
        refreshOrder();
        showCheckout(false);
    }

    // ---------- Showing the order ----------

    // Refills the receipt from the draft and updates the total.
    private void refreshOrder() {
        lineData.clear();
        for (OrderLine line : shop.getDraft().getLines()) {
            lineData.addElement(makeReceiptRow(line));
        }
        totalLabel.setText("TOTAL  " + Money.format(shop.getDraft().getTotal()));
    }

    // One receipt row: the item on the left (wrapped if long), its price at the right edge, each add-on
    // indented below it, and a dashed line under it, e.g.
    //   2 x Meowgantic Meotte (Latte)     $11.50
    //       + Oat Milk (+$0.75)
    //   - - - - - - - - - - - - - - - - - - - -
    // BEYOND CSC110: text starting with <html> is shown like a tiny web page, so <br> starts a new line.
    // HTML squashes runs of spaces into one, so every space becomes &nbsp; (a space HTML keeps).
    private String makeReceiptRow(OrderLine line) {
        ArrayList<String> itemLines = wrap(line.getItemText());
        String row = "<html>" + toHtml(padBetween(itemLines.get(0), Money.format(line.getLinePrice())));
        for (int i = 1; i < itemLines.size(); i++) {
            row = row + "<br>" + toHtml(itemLines.get(i));
        }
        for (AddOn addOn : line.getAddOns()) {
            row = row + "<br>" + toHtml("    + " + addOn.toString());
        }
        return row + "<br>" + toHtml("- ".repeat(RECEIPT_WIDTH / 2)) + "</html>";
    }

    // Plain text made safe for HTML: & < > become their HTML codes (so a name can't turn into HTML),
    // and every space becomes &nbsp;.
    private String toHtml(String text) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return safe.replace(" ", "&nbsp;");
    }

    // Splits long item text into lines of at most ITEM_TEXT_WIDTH letters, breaking at a space when it can.
    // Lines after the first are indented, e.g. "1 x Meow BOOM! Build your Meow" / "    Pop (Green Tea)".
    private ArrayList<String> wrap(String text) {
        ArrayList<String> lines = new ArrayList<String>();
        while (text.length() > ITEM_TEXT_WIDTH) {
            int cut = text.lastIndexOf(" ", ITEM_TEXT_WIDTH);
            if (cut <= 4) {
                cut = ITEM_TEXT_WIDTH;
            }
            lines.add(text.substring(0, cut));
            text = "    " + text.substring(cut).trim();
        }
        lines.add(text);
        return lines;
    }

    // left and right with enough spaces between them that the row is RECEIPT_WIDTH letters wide
    // (always at least one space).
    private String padBetween(String left, String right) {
        String row = left + " ";
        while (row.length() + right.length() < RECEIPT_WIDTH) {
            row = row + " ";
        }
        return row + right;
    }

    // A line was clicked: open the pop-up filled in with that line, to update or remove it.
    private void lineClicked() {
        int index = lineList.getSelectedIndex();
        if (index < 0) {
            return;
        }
        MenuItem item = shop.getDraft().getLine(index).getItem();
        ItemDialog dialog = new ItemDialog(SwingUtilities.getWindowAncestor(this), shop, item, index);
        dialog.setVisible(true);
        refreshOrder();
    }
}
