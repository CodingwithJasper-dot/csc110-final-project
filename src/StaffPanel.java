import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

// The Staff tab. Holds the staff screens as inner tabs: Menu Setup and the Order Queue.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class StaffPanel extends JPanel {
    private OrderQueuePanel queuePanel;

    public StaffPanel(Shop shop) {
        setLayout(new BorderLayout());
        queuePanel = new OrderQueuePanel(shop);
        JTabbedPane innerTabs = new JTabbedPane();
        innerTabs.addTab("Menu Setup", new MenuSetupPanel(shop));
        innerTabs.addTab("Order Queue", queuePanel);
        // BEYOND CSC110: a change listener runs when a different inner tab is clicked.
        innerTabs.addChangeListener(e -> refresh());
        add(innerTabs, BorderLayout.CENTER);
    }

    // Reloads the order queue, so orders the customer just submitted show up.
    // MainWindow calls this whenever the Staff tab is opened.
    public void refresh() {
        queuePanel.refresh();
    }
}
