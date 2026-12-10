import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.QuadCurve2D;

// One cartoon kitten for the decorations (UI only, not part of the shop): where it is, which way and
// how fast it runs, its fur color, and how to draw itself with circles and triangles.
public class Kitten {
    public static final int WIDTH = 70;
    public static final int HEIGHT = 50;
    public static final Color GINGER = new Color(245, 155, 70);
    public static final Color GREY = new Color(175, 175, 185);
    public static final Color SNOW = new Color(255, 248, 236);
    public static final Color PEACH = new Color(250, 200, 160);
    public static final Color SMOKE = new Color(130, 140, 160);
    public static final Color COCOA = new Color(205, 160, 120);
    private static final Color EYE = new Color(40, 30, 25);
    private static final Color NOSE = new Color(240, 140, 160);

    private double x;
    private double y;
    private double speedX;
    private double speedY;
    private Color fur;
    // Counts moves, so the legs can swap back and forth while it runs.
    private int steps;

    public Kitten(double x, double y, double speedX, double speedY, Color fur) {
        this.x = x;
        this.y = y;
        this.speedX = speedX;
        this.speedY = speedY;
        this.fur = fur;
        steps = 0;
    }

    public double getX() {
        return x;
    }

    // Takes one step in the direction it is running.
    public void move() {
        x = x + speedX;
        y = y + speedY;
        steps = steps + 1;
    }

    // Turns around when it reaches an edge of the area, so it stays inside (main menu).
    public void bounceInside(int areaWidth, int areaHeight) {
        if ((x < 0 && speedX < 0) || (x + WIDTH > areaWidth && speedX > 0)) {
            speedX = -speedX;
        }
        if ((y < 0 && speedY < 0) || (y + HEIGHT > areaHeight && speedY > 0)) {
            speedY = -speedY;
        }
    }

    // True once the kitten has run completely past the left or right edge.
    public boolean isOffScreen(int areaWidth) {
        return x + WIDTH < 0 || x > areaWidth;
    }

    // Draws the kitten facing the way it runs, with a little hop every few steps.
    // BEYOND CSC110: Graphics2D is Swing's drawing tool. create() makes a copy we can move and flip
    // (translate, scale) without changing the original; dispose() throws the copy away.
    public void draw(Graphics2D original) {
        Graphics2D g = (Graphics2D) original.create();
        int hop = 0;
        if (steps % 12 < 6) {
            hop = -3;
        }
        if (speedX < 0) {
            g.translate(x + WIDTH, y + hop);
            g.scale(-1, 1);
        } else {
            g.translate(x, y + hop);
        }
        drawBody(g);
        drawFace(g);
        g.dispose();
    }

    // Tail, legs, body and ears, drawn facing right with (0, 0) at the top-left corner.
    private void drawBody(Graphics2D g) {
        g.setColor(fur);
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(14, 30, 0, 28, 4, 8));
        int legShift = 0;
        if (steps % 8 < 4) {
            legShift = 4;
        }
        g.fillOval(14 + legShift, 38, 8, 10);
        g.fillOval(24 - legShift, 38, 8, 10);
        g.fillOval(38 + legShift, 38, 8, 10);
        g.fillOval(48 - legShift, 38, 8, 10);
        g.fillOval(10, 20, 46, 24);
        g.fillOval(40, 8, 28, 26);
        g.fillPolygon(new Polygon(new int[] {42, 45, 53}, new int[] {16, 0, 11}, 3));
        g.fillPolygon(new Polygon(new int[] {56, 64, 67}, new int[] {11, 0, 17}, 3));
    }

    // Eyes, nose and whiskers.
    private void drawFace(Graphics2D g) {
        g.setColor(EYE);
        g.fillOval(49, 17, 5, 6);
        g.fillOval(59, 17, 5, 6);
        g.setColor(Color.WHITE);
        g.fillOval(50, 18, 2, 2);
        g.fillOval(60, 18, 2, 2);
        g.setColor(NOSE);
        g.fillOval(55, 24, 4, 3);
        g.setColor(EYE);
        g.setStroke(new BasicStroke(1));
        g.drawLine(48, 26, 38, 24);
        g.drawLine(48, 28, 38, 30);
        g.drawLine(65, 26, 74, 24);
        g.drawLine(65, 28, 74, 30);
    }
}
