import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

// Staff screen for submitted orders: shows each one (number, name, status, total and every line) oldest
// first, filters by status, finds one by number, moves the selected order one step forward, and shows its receipt.
// The rules themselves live in Shop.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a tab.
public class OrderQueuePanel extends JPanel {
    private static final String ALL = "All";

    private Shop shop;
    private JComboBox<String> filterBox = new JComboBox<String>(
            new String[] {ALL, Order.SUBMITTED, Order.PREPARING, Order.READY, Order.PICKED_UP});
    private JTextField findField = new JTextField(6);
    // BEYOND CSC110: a "model" holds the rows a list shows; we refill it from the Shop.
    private DefaultListModel<String> rowData = new DefaultListModel<String>();
    private JList<String> orderList = new JList<String>(rowData);
    // The orders the list is showing right now, in the same order as its rows.
    private ArrayList<Order> shownOrders = new ArrayList<Order>();
    private JLabel messageLabel = new JLabel(" ");

    public OrderQueuePanel(Shop shop) {
        this.shop = shop;
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.CREAM);
        add(buildTopBar(), BorderLayout.NORTH);
        orderList.setFont(Theme.ITEM_FONT);
        JScrollPane scroll = new JScrollPane(orderList);
        scroll.setBorder(Theme.border("Orders (oldest first)"));
        add(scroll, BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
        refresh();
    }

    // Reloads the list using the chosen filter. Called whenever the queue tab is opened and after each change.
    public void refresh() {
        String filter = (String) filterBox.getSelectedItem();
        ArrayList<Order> shown = shop.getOrders();
        if (!filter.equals(ALL)) {
            shown = shop.getOrdersWithStatus(filter);
        }
        shownOrders = shown;
        rowData.clear();
        for (Order order : shown) {
            rowData.addElement(makeRow(order));
        }
    }

    // One tall row: the order's heading in bold, then each line it has on its own line.
    // BEYOND CSC110: Swing shows text that starts with <html> as a tiny web page, so <b> is bold
    // and <br> starts a new line. That lets one list row show several lines.
    private String makeRow(Order order) {
        String row = "<html><b>" + safe(order.toString()) + "</b>";
        for (OrderLine line : order.getLines()) {
            row = row + "<br>&nbsp;&nbsp;&nbsp;" + safe(line.getDescription());
        }
        return row + "<br>&nbsp;</html>";
    }

    // Stops a typed name like "<b>" from being read as HTML: & < > become their safe HTML codes.
    private String safe(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // The order in the selected row, or null if no row is selected.
    private Order getSelectedOrder() {
        int index = orderList.getSelectedIndex();
        if (index == -1) {
            return null;
        }
        return shownOrders.get(index);
    }

    // Selects the row showing this order (if it is shown) and scrolls to it.
    private void selectOrder(Order order) {
        int index = shownOrders.indexOf(order);
        if (index != -1) {
            orderList.setSelectedIndex(index);
            orderList.ensureIndexIsVisible(index);
        }
    }

    // ---------- Building the screen ----------

    private JPanel buildTopBar() {
        JPanel bar = Theme.panel(new FlowLayout(FlowLayout.LEFT));
        bar.add(new JLabel("Show:"));
        bar.add(filterBox);
        bar.add(new JLabel("     Find order #:"));
        bar.add(findField);
        JButton findButton = Theme.button("Find");
        bar.add(findButton);
        // BEYOND CSC110: these lambdas (->) are short methods Swing runs when the user picks or clicks.
        filterBox.addActionListener(e -> filterChanged());
        findButton.addActionListener(e -> findClicked());
        findField.addActionListener(e -> findClicked());
        return bar;
    }

    private JPanel buildBottomBar() {
        JPanel bar = Theme.panel(new FlowLayout(FlowLayout.LEFT));
        JButton advanceButton = Theme.button("Advance selected order →");
        advanceButton.addActionListener(e -> advanceClicked());
        bar.add(advanceButton);
        JButton receiptButton = Theme.button("Show receipt");
        receiptButton.addActionListener(e -> receiptClicked());
        bar.add(receiptButton);
        JButton salesButton = Theme.button("Sales summary");
        salesButton.addActionListener(e -> salesClicked());
        bar.add(salesButton);
        bar.add(messageLabel);
        return bar;
    }

    // ---------- What the buttons do ----------

    private void filterChanged() {
        messageLabel.setText(" ");
        refresh();
    }

    // Moves the selected order one step and keeps it selected so staff can see its new status.
    private void advanceClicked() {
        Order selected = getSelectedOrder();
        if (selected == null) {
            messageLabel.setText("Please click an order in the list first.");
            return;
        }
        String error = shop.advanceOrder(selected.getNumber());
        if (error.equals("")) {
            messageLabel.setText("Order " + selected.getNumber() + " is now " + selected.getStatus() + ".");
        } else {
            messageLabel.setText(error);
        }
        refresh();
        selectOrder(selected);
    }

    // Shows the selected order's receipt in a pop-up.
    private void receiptClicked() {
        Order selected = getSelectedOrder();
        if (selected == null) {
            messageLabel.setText("Please click an order in the list first.");
            return;
        }
        messageLabel.setText(" ");
        JOptionPane.showMessageDialog(this, Theme.receipt(selected.getReceiptText()),
                "Receipt for order " + selected.getNumber(), JOptionPane.PLAIN_MESSAGE);
    }

    // Shows the completed (READY or PICKED_UP) order count and sales total in a pop-up.
    private void salesClicked() {
        messageLabel.setText(" ");
        String summary = "Completed orders (READY or PICKED_UP): " + shop.getCompletedCount() + "\n"
                + "Sales total: " + Money.format(shop.getSalesTotal());
        JOptionPane.showMessageDialog(this, summary, "Sales summary", JOptionPane.INFORMATION_MESSAGE);
    }

    // Shows all orders and selects the one with the typed number.
    private void findClicked() {
        int number = readNumber(findField.getText());
        Order order = shop.findOrder(number);
        if (order == null) {
            messageLabel.setText("There is no order with that number.");
            return;
        }
        filterBox.setSelectedItem(ALL);
        refresh();
        selectOrder(order);
        messageLabel.setText("Found order " + number + " (" + order.getStatus() + ").");
    }

    // The typed text as a whole number, or -1 if it isn't one.
    private int readNumber(String text) {
        // BEYOND CSC110: try/catch handles text that isn't a number instead of crashing the app.
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
