import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// The app's main window, with two tabs: Customer (build an order) and Staff (menu and queue).
// BEYOND CSC110: this class extends JFrame (inheritance), Swing's class for a desktop window.
public class MainWindow extends JFrame {

    public MainWindow(Shop shop) {
        super("Java Nook");
        JTabbedPane tabs = new JTabbedPane();
        CustomerPanel customerPanel = new CustomerPanel(shop);
        tabs.addTab("Customer", customerPanel);
        tabs.addTab("Staff", new StaffPanel(shop));
        // BEYOND CSC110: a change listener runs when a different tab is clicked. Reloading the
        // Customer tab then shows any menu changes staff just made.
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == customerPanel) {
                customerPanel.refresh();
            }
        });
        add(tabs);
        setSize(1280, 740);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
