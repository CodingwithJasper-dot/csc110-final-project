import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

// The main menu (F11, D36): a bubbly card that welcomes the player to Java Nook and lets them play as
// the Customer or the Staff, or quit, while seven kittens run around the dark brown background.
// It only asks MainWindow to show the chosen screen.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class StartPanel extends JPanel {
    // How often the kittens move, in milliseconds (about 30 times a second).
    private static final int TICK = 33;
    private static final int CARD_ROUNDNESS = 60;

    private ArrayList<Kitten> kittens = new ArrayList<Kitten>();
    private JPanel card;
    // BEYOND CSC110: a Swing Timer runs moveKittens() again and again, every TICK milliseconds.
    private Timer timer = new Timer(TICK, e -> moveKittens());

    public StartPanel(MainWindow window) {
        setLayout(new GridBagLayout());
        setBackground(Theme.ROAST);
        kittens.add(new Kitten(60, 60, 4, 2, Kitten.GINGER));
        kittens.add(new Kitten(900, 120, -3, 3, Kitten.GREY));
        kittens.add(new Kitten(400, 560, 5, -2, Kitten.SNOW));
        kittens.add(new Kitten(1100, 500, -4, -3, Kitten.PEACH));
        kittens.add(new Kitten(200, 350, 6, 1, Kitten.SMOKE));
        kittens.add(new Kitten(700, 40, -5, 2, Kitten.COCOA));
        kittens.add(new Kitten(1000, 300, 3, -4, Kitten.GINGER));
        card = clearPanel(new BorderLayout(0, 24));
        card.setBorder(BorderFactory.createEmptyBorder(36, 64, 32, 64));
        card.add(buildWelcome(), BorderLayout.NORTH);
        card.add(buildRoleButtons(window), BorderLayout.CENTER);
        card.add(buildQuitRow(window), BorderLayout.SOUTH);
        add(card);
    }

    // MainWindow starts the kittens when the menu is shown and stops them when it is hidden.
    public void startKittens() {
        timer.start();
    }

    public void stopKittens() {
        timer.stop();
    }

    private void moveKittens() {
        for (Kitten kitten : kittens) {
            kitten.move();
            kitten.bounceInside(getWidth(), getHeight());
        }
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent to draw the panel. We draw the brown background,
    // then the kittens, then the card's bubbly shape on top, so kittens run behind the card.
    // Swing draws the card's words and buttons after this.
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Kitten kitten : kittens) {
            kitten.draw(g);
        }
        Rectangle box = card.getBounds();
        g.setColor(Theme.ESPRESSO);
        g.fillRoundRect(box.x + 8, box.y + 10, box.width, box.height, CARD_ROUNDNESS, CARD_ROUNDNESS);
        g.setColor(Theme.CREAM);
        g.fillRoundRect(box.x, box.y, box.width, box.height, CARD_ROUNDNESS, CARD_ROUNDNESS);
        g.setColor(Theme.CARAMEL);
        g.setStroke(new BasicStroke(6));
        g.drawRoundRect(box.x + 3, box.y + 3, box.width - 6, box.height - 6, CARD_ROUNDNESS, CARD_ROUNDNESS);
    }

    // The title and tagline at the top of the card.
    private JPanel buildWelcome() {
        JPanel welcome = clearPanel(new GridLayout(3, 1, 0, 4));
        welcome.add(makeLabel("Welcome to", Theme.TITLE_FONT, Theme.MOCHA));
        welcome.add(makeLabel("Java Nook", Theme.BUBBLE_TITLE_FONT, Theme.ESPRESSO));
        welcome.add(makeLabel("A cozy cat cafe: coffee, boba and fresh treats.", Theme.ITEM_FONT, Theme.MOCHA));
        return welcome;
    }

    // The question and the two big role buttons.
    private JPanel buildRoleButtons(MainWindow window) {
        JPanel area = clearPanel(new BorderLayout(0, 14));
        area.add(makeLabel("Who do you want to play as?", Theme.SECTION_FONT, Theme.ESPRESSO), BorderLayout.NORTH);
        JPanel buttons = clearPanel(new FlowLayout(FlowLayout.CENTER, 24, 4));
        JButton customerButton = new BubbleButton("Play as Customer", Theme.CARAMEL);
        JButton staffButton = new BubbleButton("Play as Staff", Theme.MOCHA);
        // BEYOND CSC110: these lambdas (->) are short methods Swing runs when a button is clicked.
        customerButton.addActionListener(e -> window.showRole(MainWindow.CUSTOMER));
        staffButton.addActionListener(e -> window.showRole(MainWindow.STAFF));
        buttons.add(customerButton);
        buttons.add(staffButton);
        area.add(buttons, BorderLayout.CENTER);
        area.add(makeLabel("Customer: order from the menu.   Staff: set up the menu, make orders, hand them over.",
                Theme.ITEM_FONT, Theme.MOCHA), BorderLayout.SOUTH);
        return area;
    }

    // A small Quit button at the bottom. Quitting saves the shop first, like closing the window.
    private JPanel buildQuitRow(MainWindow window) {
        JPanel row = clearPanel(new FlowLayout(FlowLayout.CENTER));
        JButton quitButton = new BubbleButton("Quit", Theme.ROAST);
        quitButton.setFont(Theme.SECTION_FONT);
        quitButton.addActionListener(e -> window.saveAndExit());
        row.add(quitButton);
        return row;
    }

    // A see-through panel, so the bubbly card shape drawn behind it shows.
    private JPanel clearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private JLabel makeLabel(String text, Font font, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }
}
