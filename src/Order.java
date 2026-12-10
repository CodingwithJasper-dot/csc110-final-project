import java.util.ArrayList;

// A group of order lines and their total. Right now it is the customer's draft;
// the order number, status and submit come in F5.
public class Order {
    private ArrayList<OrderLine> lines;

    public Order() {
        lines = new ArrayList<OrderLine>();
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

    // The sum of every line's price.
    public int getTotal() {
        int total = 0;
        for (OrderLine line : lines) {
            total = total + line.getLinePrice();
        }
        return total;
    }
}
