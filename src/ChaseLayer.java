import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.Timer;

// A see-through layer over the Customer and Staff screens. Every 20 to 45 seconds, a grey kitten runs
// across the bottom of the window with a ginger kitten chasing it, then both disappear off the edge.
// It never takes clicks, so the screen under it keeps working.
// BEYOND CSC110: this class extends JComponent (inheritance). MainWindow puts it on the window's
// "glass pane", a clear sheet that sits on top of everything else.
public class ChaseLayer extends JComponent {
    private static final int TICK = 33;
    private static final int SPEED = 9;
    private static final int GAP = 110;
    private static final int MIN_WAIT_SECONDS = 20;
    private static final int MAX_WAIT_SECONDS = 45;

    private Kitten runner;
    private Kitten chaser;
    private boolean chasing = false;
    private int ticksUntilChase;
    // BEYOND CSC110: a Swing Timer runs tick() again and again, every TICK milliseconds.
    private Timer timer = new Timer(TICK, e -> tick());

    public ChaseLayer() {
        setOpaque(false);
    }

    // Turns chases on (Customer and Staff screens) or off (main menu, which has its own kittens).
    public void setAllowed(boolean allowed) {
        if (allowed && !timer.isRunning()) {
            waitForNextChase();
            timer.start();
        } else if (!allowed) {
            timer.stop();
            chasing = false;
            setVisible(false);
        }
    }

    // Picks a random wait (Math.random() gives a number from 0 up to 1) before the next chase.
    private void waitForNextChase() {
        int seconds = MIN_WAIT_SECONDS + (int) (Math.random() * (MAX_WAIT_SECONDS - MIN_WAIT_SECONDS + 1));
        ticksUntilChase = seconds * 1000 / TICK;
    }

    private void tick() {
        if (!chasing) {
            ticksUntilChase = ticksUntilChase - 1;
            if (ticksUntilChase <= 0) {
                startChase();
            }
            return;
        }
        runner.move();
        chaser.move();
        repaint();
        if (runner.isOffScreen(getWidth()) && chaser.isOffScreen(getWidth())) {
            chasing = false;
            setVisible(false);
            waitForNextChase();
        }
    }

    // Puts both kittens just past one edge (left or right, chosen at random), the chaser behind.
    private void startChase() {
        int y = getHeight() - Kitten.HEIGHT - 12;
        if (Math.random() < 0.5) {
            runner = new Kitten(-Kitten.WIDTH, y, SPEED, 0, Kitten.GREY);
            chaser = new Kitten(-Kitten.WIDTH - GAP, y, SPEED, 0, Kitten.GINGER);
        } else {
            runner = new Kitten(getWidth(), y, -SPEED, 0, Kitten.GREY);
            chaser = new Kitten(getWidth() + GAP, y, -SPEED, 0, Kitten.GINGER);
        }
        chasing = true;
        setVisible(true);
    }

    // BEYOND CSC110: Swing calls paintComponent to draw this layer; we draw only the two kittens.
    protected void paintComponent(Graphics graphics) {
        if (!chasing) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        runner.draw(g);
        chaser.draw(g);
    }
}
