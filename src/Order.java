import java.util.ArrayList;

// A group of order lines with a number, a status and a total. It starts as the customer's DRAFT;
// at submit it gets its number and the customer's name, and its prices are locked. Knows its status steps (D5).
public class Order {
    public static final String DRAFT = "DRAFT";
    public static final String SUBMITTED = "SUBMITTED";
    public static final String PREPARING = "PREPARING";
    public static final String READY = "READY";
    public static final String PICKED_UP = "PICKED_UP";
    // How many letters wide a receipt is; prices end at this column.
    private static final int RECEIPT_WIDTH = 40;

    private ArrayList<OrderLine> lines;
    private int number;
    private String status;
    private String customerName;

    // A new, empty draft. It has no number (0) and no name ("") until it is submitted.
    public Order() {
        lines = new ArrayList<OrderLine>();
        number = 0;
        status = DRAFT;
        customerName = "";
    }

    // Used only by ShopFile when loading a saved order. Its lines are added after, one by one.
    public Order(int number, String status, String customerName) {
        lines = new ArrayList<OrderLine>();
        this.number = number;
        this.status = status;
        this.customerName = customerName;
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

    public String getCustomerName() {
        return customerName;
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
    // Locks every line's price, gives the order its number and the customer's name, and moves it to SUBMITTED.
    public void submit(int orderNumber, String name) {
        for (OrderLine line : lines) {
            line.lockPrice();
        }
        number = orderNumber;
        customerName = name;
        status = SUBMITTED;
    }

    // The status this order moves to next (D5): one step forward only.
    // Returns "" when there is no next step (a DRAFT is submitted instead, and READY is the last step
    // in the queue; a READY order only becomes PICKED_UP at the pickup counter).
    public String getNextStatus() {
        if (status.equals(SUBMITTED)) {
            return PREPARING;
        } else if (status.equals(PREPARING)) {
            return READY;
        } else {
            return "";
        }
    }

    // Only Shop calls this, after checking getNextStatus() isn't "".
    public void advanceStatus() {
        status = getNextStatus();
    }

    // Only Shop calls this, after checking the order is READY and went to the right customer (D33).
    public void markPickedUp() {
        status = PICKED_UP;
    }

    // READY and PICKED_UP orders are both finished, so both count in the sales summary.
    public boolean isCompleted() {
        return status.equals(READY) || status.equals(PICKED_UP);
    }

    // The heading of an order in the staff queue, e.g. "Order 1001  |  Jasper  |  SUBMITTED  |  $11.50".
    public String toString() {
        return "Order " + number + "  |  " + customerName + "  |  " + status + "  |  " + Money.format(getTotal());
    }

    // The receipt as plain text, one row per line of text, e.g.
    //   Order 1001  -  Jasper
    //   Status: SUBMITTED
    //   2 x Meowgantic Meotte (Latte)     $11.50
    //       + Oat Milk
    //   Total                             $11.50
    // Prices come from getLinePrice(), so a submitted order always shows its agreed prices.
    public String getReceiptText() {
        String dashes = "-".repeat(RECEIPT_WIDTH);
        String text = "Java Nook\n" + "Order " + number + "  -  " + customerName + "\n"
                + "Status: " + status + "\n" + dashes + "\n";
        for (OrderLine line : lines) {
            text = text + receiptRow(line.getItemText(), Money.format(line.getLinePrice()));
            for (AddOn addOn : line.getAddOns()) {
                text = text + "    + " + addOn.getName() + "\n";
            }
        }
        return text + dashes + "\n" + receiptRow("Total", Money.format(getTotal()));
    }

    // One receipt row: words on the left, a price on the right, with spaces between so the
    // prices line up at RECEIPT_WIDTH letters (at least one space if the words are long).
    private String receiptRow(String left, String right) {
        String row = left + " ";
        while (row.length() + right.length() < RECEIPT_WIDTH) {
            row = row + " ";
        }
        return row + right + "\n";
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
