import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

// The Staff tab. Holds the staff screens as inner tabs: Menu Setup now, the Order Queue later (F6).
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class StaffPanel extends JPanel {

    public StaffPanel(Shop shop) {
        setLayout(new BorderLayout());
        JTabbedPane innerTabs = new JTabbedPane();
        innerTabs.addTab("Menu Setup", new MenuSetupPanel(shop));
        add(innerTabs, BorderLayout.CENTER);
    }
}
