import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

// The app's main window. It starts on the role choice (F11, D36), then shows the Customer screen
// (build an order) or the Staff screen (menu, queue, pickup). Saves the whole shop when it is closed.
// BEYOND CSC110: this class extends JFrame (inheritance), Swing's class for a desktop window.
public class MainWindow extends JFrame {
    public static final String START = "START";
    public static final String CUSTOMER = "CUSTOMER";
    public static final String STAFF = "STAFF";

    // BEYOND CSC110: a CardLayout stacks screens like a deck of cards and shows one at a time.
    private CardLayout cards = new CardLayout();
    private JPanel screens = new JPanel(cards);
    private CustomerPanel customerPanel;
    private StaffPanel staffPanel;
    private StartPanel startPanel;
    private ChaseLayer chaseLayer = new ChaseLayer();
    private Shop shop;

    public MainWindow(Shop shop) {
        super("Java Nook");
        this.shop = shop;
        customerPanel = new CustomerPanel(shop);
        staffPanel = new StaffPanel(shop);
        startPanel = new StartPanel(this);
        screens.add(startPanel, START);
        screens.add(makeRoleScreen("Customer", customerPanel), CUSTOMER);
        screens.add(makeRoleScreen("Staff", staffPanel), STAFF);
        add(screens);
        // BEYOND CSC110: the glass pane is a clear sheet over the whole window; the kitten chases run on it.
        setGlassPane(chaseLayer);
        showRole(START);
        setSize(1280, 740);
        setLocationRelativeTo(null);
        // BEYOND CSC110: we handle closing ourselves, so the shop is saved before the app exits.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });
    }

    // Shows one screen: START, CUSTOMER or STAFF. The role's screen is reloaded first,
    // so it shows changes made in the other role (new menu items, newly submitted orders).
    // Kittens run around the main menu; on the role screens, two kittens chase across now and then.
    public void showRole(String role) {
        if (role.equals(CUSTOMER)) {
            customerPanel.refresh();
        } else if (role.equals(STAFF)) {
            staffPanel.refresh();
        }
        if (role.equals(START)) {
            chaseLayer.setAllowed(false);
            startPanel.startKittens();
        } else {
            startPanel.stopKittens();
            chaseLayer.setAllowed(true);
        }
        cards.show(screens, role);
    }

    // A role's screen: a bar saying who you are playing as, with a Main menu button, above the role's panel.
    private JPanel makeRoleScreen(String roleName, JPanel rolePanel) {
        JPanel screen = new JPanel(new BorderLayout());
        JPanel bar = Theme.panel(new FlowLayout(FlowLayout.LEFT));
        JLabel playingAs = new JLabel("Playing as: " + roleName + "   ");
        playingAs.setFont(Theme.SECTION_FONT);
        playingAs.setForeground(Theme.ESPRESSO);
        bar.add(playingAs);
        JButton menuButton = Theme.button("← Main menu");
        // BEYOND CSC110: this lambda (->) is a short method Swing runs when the button is clicked.
        menuButton.addActionListener(e -> showRole(START));
        bar.add(menuButton);
        screen.add(bar, BorderLayout.NORTH);
        screen.add(rolePanel, BorderLayout.CENTER);
        return screen;
    }

    // Saves everything (menu, add-ons, orders) to the save file, then closes the app.
    // Runs when the window is closed or Quit is clicked on the main menu.
    // If saving fails, staff are told and can choose to close anyway or keep the app open.
    public void saveAndExit() {
        String error = ShopFile.save(shop, Main.SAVE_PATH);
        if (!error.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this, error + "\nClose without saving?",
                    "Save failed", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }
}
