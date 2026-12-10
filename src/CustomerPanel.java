import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

// Customer screen: the menu board on the left and the order on the right. Clicking a menu item opens an
// ItemDialog to choose size, add-ons and how many; then the customer adds another item or goes to checkout.
// Clicking a line in the order opens the dialog again to change or remove it.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class CustomerPanel extends JPanel {
    private static final String ORDER_TITLE = "Your order (click a line to change it)";
    private static final String CHECKOUT_TITLE = "Checkout: please check your order";

    private Shop shop;
    private MenuBoardPanel menuBoard;
    private JPanel orderArea = Theme.panel(new BorderLayout(4, 4));
    // BEYOND CSC110: a "model" holds the rows a list shows; we refill it from the Shop.
    private DefaultListModel<OrderLine> lineData = new DefaultListModel<OrderLine>();
    private JList<OrderLine> lineList = new JList<OrderLine>(lineData);
    private JLabel totalLabel = new JLabel("Total: $0.00");
    // While ordering only "Go to checkout" shows; at checkout "Submit order" and "Back to menu" show instead.
    private JButton checkoutButton = Theme.button("Go to checkout");
    private JButton submitButton = Theme.button("Submit order");
    private JButton backButton = Theme.button("← Back to menu (add more items)");

    public CustomerPanel(Shop shop) {
        this.shop = shop;
        this.menuBoard = new MenuBoardPanel(shop, this);
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.CREAM);
        add(new JScrollPane(menuBoard), BorderLayout.CENTER);
        add(buildOrderArea(), BorderLayout.EAST);
        refresh();
    }

    // Reloads the menu board and the order. MainWindow calls this whenever the Customer tab is opened,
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
        orderArea.setPreferredSize(new Dimension(430, 100));
        lineList.setSelectionBackground(Theme.CARAMEL);
        lineList.setFont(Theme.ITEM_FONT);
        orderArea.add(new JScrollPane(lineList), BorderLayout.CENTER);
        // BEYOND CSC110: a selection listener runs when a line is clicked. getValueIsAdjusting() is true
        // while the mouse button is still down, so we wait for the click to finish.
        lineList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                lineClicked();
            }
        });

        totalLabel.setFont(Theme.TITLE_FONT);
        totalLabel.setForeground(Theme.ESPRESSO);
        checkoutButton.setFont(Theme.SECTION_FONT);
        submitButton.setFont(Theme.SECTION_FONT);
        // BEYOND CSC110: each "e -> ..." is a lambda: the code to run when that button is clicked.
        checkoutButton.addActionListener(e -> showCheckout(true));
        submitButton.addActionListener(e -> submitOrder());
        backButton.addActionListener(e -> showCheckout(false));
        JPanel bottom = Theme.panel(new GridLayout(0, 1, 0, 6));
        bottom.add(totalLabel);
        bottom.add(checkoutButton);
        bottom.add(submitButton);
        bottom.add(backButton);
        orderArea.add(bottom, BorderLayout.SOUTH);
        showCheckout(false);
        return orderArea;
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

    // Asks the Shop to submit the draft. On success, shows the order number and starts a fresh order;
    // otherwise shows why it can't be submitted.
    private void submitOrder() {
        String error = shop.submitDraft();
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error, "Can't submit yet", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Order order = shop.getLatestOrder();
        JOptionPane.showMessageDialog(this, "Thank you! Your order number is " + order.getNumber()
                + ".\nTotal: " + Money.format(order.getTotal()), "Order submitted", JOptionPane.INFORMATION_MESSAGE);
        refreshOrder();
        showCheckout(false);
    }

    // ---------- Showing the order ----------

    // Refills the line list from the draft and updates the total.
    private void refreshOrder() {
        lineData.clear();
        for (OrderLine line : shop.getDraft().getLines()) {
            lineData.addElement(line);
        }
        totalLabel.setText("Total: " + Money.format(shop.getDraft().getTotal()));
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
