import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

// The Staff tab. Holds the staff screens as inner tabs: Menu Setup, the Order Queue and the Pickup counter.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class StaffPanel extends JPanel {
    private OrderQueuePanel queuePanel;
    private PickupPanel pickupPanel;

    public StaffPanel(Shop shop) {
        setLayout(new BorderLayout());
        queuePanel = new OrderQueuePanel(shop);
        pickupPanel = new PickupPanel(shop);
        JTabbedPane innerTabs = new JTabbedPane();
        innerTabs.addTab("Menu Setup", new MenuSetupPanel(shop));
        innerTabs.addTab("Order Queue", queuePanel);
        innerTabs.addTab("Pickup", pickupPanel);
        // BEYOND CSC110: a change listener runs when a different inner tab is clicked.
        innerTabs.addChangeListener(e -> refresh());
        add(innerTabs, BorderLayout.CENTER);
    }

    // Reloads the order queue and the pickup counter, so new or advanced orders show up.
    // MainWindow calls this whenever the Staff screen is shown.
    public void refresh() {
        queuePanel.refresh();
        pickupPanel.refresh();
    }
}
