import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

// The app's main window, with two tabs: Customer (build an order) and Staff (menu and queue).
// BEYOND CSC110: this class extends JFrame (inheritance), Swing's class for a desktop window.
public class MainWindow extends JFrame {

    public MainWindow(Shop shop) {
        super("Java Nook");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Customer", new JLabel("The order builder is coming in F2.", SwingConstants.CENTER));
        tabs.addTab("Staff", new StaffPanel(shop));
        add(tabs);
        setSize(1150, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}
