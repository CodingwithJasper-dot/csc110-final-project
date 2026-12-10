import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

// A puffy, pill-shaped button for the main menu: a soft shadow under it, a shiny highlight on top,
// and a lighter color when the mouse is over it.
// BEYOND CSC110: this class extends JButton (inheritance) and replaces how the button is drawn.
public class BubbleButton extends JButton {
    private static final int SHADOW = 5;
    private Color color;

    public BubbleButton(String text, Color color) {
        super(text);
        this.color = color;
        setFont(Theme.BUBBLE_BUTTON_FONT);
        setForeground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(14, 34, 14 + SHADOW, 34));
        // We draw the background ourselves, so Swing shouldn't draw its own square one.
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the button needs drawing.
    // We draw the pill shapes, then super.paintComponent draws the text on top.
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight() - SHADOW;
        g.setColor(Theme.ESPRESSO);
        g.fillRoundRect(0, SHADOW, w, h, h, h);
        Color face = color;
        if (getModel().isRollover()) {
            face = color.brighter();
        }
        if (getModel().isPressed()) {
            g.translate(0, 2);
        }
        g.setColor(face);
        g.fillRoundRect(0, 0, w, h, h, h);
        // The shine: a see-through white pill across the top half.
        g.setColor(new Color(255, 255, 255, 70));
        g.fillRoundRect(h / 4, 3, w - h / 2, h / 2 - 2, h / 2, h / 2);
        g.dispose();
        super.paintComponent(graphics);
    }
}
