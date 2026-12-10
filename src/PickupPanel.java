import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

// Staff pickup counter (F10, D33): READY orders on the left, waiting customers' tickets on the right.
// Staff click an order and a customer, then Hand over. Shop.pickUp decides if it is the right match.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a tab.
public class PickupPanel extends JPanel {
    private static final String ANGRY_EMOJI = "😠";
    private static final String ANGRY_TEXT = ">:(";

    private Shop shop;
    // BEYOND CSC110: a "model" holds the rows a list shows; we refill it from the Shop.
    private DefaultListModel<String> orderRows = new DefaultListModel<String>();
    private JList<String> orderList = new JList<String>(orderRows);
    private DefaultListModel<String> ticketRows = new DefaultListModel<String>();
    private JList<String> ticketList = new JList<String>(ticketRows);
    // The orders each list is showing, in the same order as its rows.
    private ArrayList<Order> shownOrders = new ArrayList<Order>();
    private ArrayList<Order> shownTickets = new ArrayList<Order>();
    private JLabel messageLabel = new JLabel(" ");

    public PickupPanel(Shop shop) {
        this.shop = shop;
        setLayout(new BorderLayout(8, 8));
        setBackground(Theme.CREAM);
        JPanel lists = Theme.panel(new GridLayout(1, 2, 8, 8));
        lists.add(makeScroll(orderList, "Ready orders (oldest first)"));
        lists.add(makeScroll(ticketList, "Waiting customers (A to Z)"));
        add(lists, BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);
        refresh();
    }

    // Reloads both lists from the Shop. Called when the tab is opened and after each hand-over.
    public void refresh() {
        shownOrders = shop.getOrdersWithStatus(Order.READY);
        orderRows.clear();
        for (Order order : shownOrders) {
            orderRows.addElement("Order " + order.getNumber() + "  |  " + Money.format(order.getTotal()));
        }
        shownTickets = shop.getWaitingCustomers();
        ticketRows.clear();
        for (Order order : shownTickets) {
            ticketRows.addElement(order.getCustomerName() + "  —  ticket #" + order.getNumber());
        }
    }

    private JScrollPane makeScroll(JList<String> list, String title) {
        list.setFont(Theme.ITEM_FONT);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(Theme.border(title));
        return scroll;
    }

    private JPanel buildBottomBar() {
        JPanel bar = Theme.panel(new FlowLayout(FlowLayout.LEFT));
        JButton handOverButton = Theme.button("Hand over order →");
        // BEYOND CSC110: this lambda (->) is a short method Swing runs when the button is clicked.
        handOverButton.addActionListener(e -> handOverClicked());
        bar.add(handOverButton);
        bar.add(messageLabel);
        return bar;
    }

    // Gives the chosen order to the chosen customer and shows what they say.
    private void handOverClicked() {
        int orderIndex = orderList.getSelectedIndex();
        int ticketIndex = ticketList.getSelectedIndex();
        if (orderIndex == -1 || ticketIndex == -1) {
            messageLabel.setText("Please click an order and a waiting customer first.");
            return;
        }
        Order order = shownOrders.get(orderIndex);
        Order ticket = shownTickets.get(ticketIndex);
        String error = shop.pickUp(order.getNumber(), ticket.getNumber());
        if (error.equals(Shop.WRONG_CUSTOMER)) {
            messageLabel.setText(" ");
            say(ticket.getCustomerName(), error + " " + angryFace());
        } else if (!error.equals("")) {
            messageLabel.setText(error);
        } else {
            messageLabel.setText("Order " + order.getNumber() + " is now " + order.getStatus() + ".");
            say(ticket.getCustomerName(), "Thank you!");
            say("Staff", "No problem! Please come again!");
            refresh();
        }
    }

    // Shows one person's words in a small pop-up, e.g. Jasper says "Thank you!".
    private void say(String who, String words) {
        JOptionPane.showMessageDialog(this, words, who + " says", JOptionPane.PLAIN_MESSAGE);
    }

    // The angry emoji, or ">:(" if the font can't draw it (many Windows fonts can't).
    // BEYOND CSC110: canDisplayUpTo returns -1 when the font can draw every character in the text.
    private String angryFace() {
        if (getFont().canDisplayUpTo(ANGRY_EMOJI) == -1) {
            return ANGRY_EMOJI;
        }
        return ANGRY_TEXT;
    }
}
