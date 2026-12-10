import java.awt.Color;
import java.awt.Font;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

// The warm, cozy coffee-shop colors and fonts used on the customer screens, plus small helpers that
// make panels, borders and buttons in that style, so every screen matches. (UI only: model classes never use it.)
// BEYOND CSC110: Color and Font are Swing/AWT classes; new Color(r, g, b) mixes red, green and blue (0-255).
public class Theme {
    public static final Color CREAM = new Color(255, 246, 232);
    public static final Color LATTE = new Color(236, 215, 186);
    public static final Color CARAMEL = new Color(196, 132, 72);
    public static final Color MOCHA = new Color(120, 80, 52);
    public static final Color ESPRESSO = new Color(66, 40, 24);

    // The bubbly main menu: a darker roast-brown background and round, bold fonts.
    // (If Comic Sans MS is missing, Java uses its normal font instead.)
    public static final Color ROAST = new Color(110, 70, 44);
    public static final Font BUBBLE_TITLE_FONT = new Font("Comic Sans MS", Font.BOLD, 52);
    public static final Font BUBBLE_BUTTON_FONT = new Font("Comic Sans MS", Font.BOLD, 20);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 15);
    public static final Font ITEM_FONT = new Font("SansSerif", Font.PLAIN, 13);
    // Slightly smaller, so the whole menu board fits on screen.
    public static final Font MENU_TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font MENU_FONT = new Font("SansSerif", Font.PLAIN, 12);
    // The order looks like a paper receipt: white paper and a typewriter font where every letter is
    // the same width, so prices line up on the right.
    public static final Color PAPER = Color.WHITE;
    public static final Font RECEIPT_FONT = new Font("Monospaced", Font.PLAIN, 12);
    public static final Font RECEIPT_TOTAL_FONT = new Font("Monospaced", Font.BOLD, 20);

    // A panel with a cream background.
    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(CREAM);
        return panel;
    }

    // A thick mocha line with a bold mocha title.
    public static TitledBorder border(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(MOCHA, 2), title);
        border.setTitleFont(SECTION_FONT);
        border.setTitleColor(MOCHA);
        return border;
    }

    // A mocha button with cream text.
    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setBackground(MOCHA);
        button.setForeground(CREAM);
        button.setFocusPainted(false);
        return button;
    }

    // A receipt to put in a pop-up: the receipt text on white paper in the typewriter font.
    // BEYOND CSC110: a JTextArea shows many lines of text; setEditable(false) stops anyone typing in it.
    public static JTextArea receipt(String receiptText) {
        JTextArea area = new JTextArea(receiptText);
        area.setFont(RECEIPT_FONT);
        area.setBackground(PAPER);
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return area;
    }
}
