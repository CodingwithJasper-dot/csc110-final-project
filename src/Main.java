import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Entry point: creates the one Shop, loads the menu from data/shop.txt, and opens the main window.
public class Main {
    public static final String SAVE_PATH = "data/shop.txt";

    public static void main(String[] args) {
        Shop shop = new Shop();
        String warning = ShopFile.load(shop, SAVE_PATH);
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(shop);
            window.setVisible(true);
            if (!warning.isEmpty()) {
                JOptionPane.showMessageDialog(window, warning, "Loading", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
