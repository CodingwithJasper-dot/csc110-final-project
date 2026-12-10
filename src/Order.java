import java.util.ArrayList;

// A group of order lines with a number, a status and a total. It starts as the customer's DRAFT;
// at submit it gets its number and its prices are locked. Knows its status steps (D5).
public class Order {
    public static final String DRAFT = "DRAFT";
    public static final String SUBMITTED = "SUBMITTED";
    public static final String PREPARING = "PREPARING";
    public static final String READY = "READY";

    private ArrayList<OrderLine> lines;
    private int number;
    private String status;

    // A new, empty draft. It has no number (0) until it is submitted.
    public Order() {
        lines = new ArrayList<OrderLine>();
        number = 0;
        status = DRAFT;
    }

    public ArrayList<OrderLine> getLines() {
        return lines;
    }

    public int getLineCount() {
        return lines.size();
    }

    public OrderLine getLine(int index) {
        return lines.get(index);
    }

    public int getNumber() {
        return number;
    }

    public String getStatus() {
        return status;
    }

    public boolean isDraft() {
        return status.equals(DRAFT);
    }

    // Only Shop calls these three, after it checks the rules.
    public void addLine(OrderLine line) {
        lines.add(line);
    }

    public void setLine(int index, OrderLine line) {
        lines.set(index, line);
    }

    public void removeLine(int index) {
        lines.remove(index);
    }

    // Only Shop calls this, after checking the order can be submitted.
    // Locks every line's price, gives the order its number, and moves it to SUBMITTED.
    public void submit(int orderNumber) {
        for (OrderLine line : lines) {
            line.lockPrice();
        }
        number = orderNumber;
        status = SUBMITTED;
    }

    // The sum of every line's price.
    public int getTotal() {
        int total = 0;
        for (OrderLine line : lines) {
            total = total + line.getLinePrice();
        }
        return total;
    }
}
