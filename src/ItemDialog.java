import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

// The pop-up a customer sees after clicking a menu item: choose the size (skipped for one-size items),
// the base (Meow Pop only), add-ons and how many, then add it to the order. Opened from a line in the
// order, it is filled in already and offers Update and Remove instead. Every change goes through Shop.
// BEYOND CSC110: this class extends JDialog (inheritance), Swing's class for a pop-up window.
public class ItemDialog extends JDialog {
    // What happened when the pop-up closed. CustomerPanel reads it with getResult().
    public static final String ADDED = "ADDED";
    public static final String CHANGED = "CHANGED";
    public static final String CANCELLED = "CANCELLED";
    private static final String PICK_A_BASE = "-- pick a base --";

    private Shop shop;
    private MenuItem item;
    private int lineIndex;
    private String result = CANCELLED;

    private JComboBox<String> sizeBox = new JComboBox<String>();
    private JComboBox<String> baseTypeBox = new JComboBox<String>();
    private JComboBox<String> flavorBox = new JComboBox<String>();
    // One checkbox per add-on the item allows; addOnChoices[i] is the add-on for addOnChecks[i].
    private ArrayList<JCheckBox> addOnChecks = new ArrayList<JCheckBox>();
    private ArrayList<AddOn> addOnChoices = new ArrayList<AddOn>();
    private JTextField quantityField = new JTextField("1", 2);

    // lineIndex is -1 for a new line, or the number of the draft line being changed.
    public ItemDialog(Window owner, Shop shop, MenuItem item, int lineIndex) {
        // BEYOND CSC110: APPLICATION_MODAL means the app waits here until the pop-up is closed.
        super(owner, item.getDisplayName(), JDialog.ModalityType.APPLICATION_MODAL);
        this.shop = shop;
        this.item = item;
        this.lineIndex = lineIndex;
        JPanel content = Theme.panel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(buildHeading(), BorderLayout.NORTH);
        content.add(buildChoices(), BorderLayout.CENTER);
        content.add(buildBottom(), BorderLayout.SOUTH);
        add(content);
        if (lineIndex >= 0) {
            fillFrom(shop.getDraft().getLine(lineIndex));
        }
        pack();
        setLocationRelativeTo(owner);
    }

    public String getResult() {
        return result;
    }

    // ---------- Building the pop-up ----------

    private JLabel buildHeading() {
        JLabel heading = new JLabel(item.getDisplayName() + " — " + Money.format(item.getBasePrice()));
        heading.setFont(Theme.TITLE_FONT);
        heading.setForeground(Theme.ESPRESSO);
        return heading;
    }

    // Size (only if there is more than one), base (only for Meow Pop), and the add-on checkboxes.
    private JPanel buildChoices() {
        JPanel rows = Theme.panel(new GridLayout(0, 1));
        String[] sizes = SizeSet.getSizes(item.getSizeSet());
        for (String size : sizes) {
            sizeBox.addItem(size);
        }
        if (sizes.length > 1) {
            rows.add(row("Size:", sizeBox));
            JLabel sizesLabel = new JLabel(SizeSet.getSizesText(item.getSizeSet()));
            sizesLabel.setForeground(Theme.MOCHA);
            rows.add(sizesLabel);
        }
        if (item.needsBase()) {
            rows.add(buildBaseRow());
        }
        JPanel choices = Theme.panel(new BorderLayout(0, 6));
        choices.add(rows, BorderLayout.NORTH);
        choices.add(buildAddOnBox(), BorderLayout.CENTER);
        return choices;
    }

    // The base for Build your Meow Pop: a type (Fruit Mix, Lemonade, Tea), then a flavor if it has one.
    private JPanel buildBaseRow() {
        baseTypeBox.addItem(PICK_A_BASE);
        for (String type : BobaBase.BASE_TYPES) {
            baseTypeBox.addItem(type);
        }
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the choice changes.
        baseTypeBox.addActionListener(e -> baseTypeChanged());
        baseTypeChanged();
        JPanel baseRow = row("Base:", baseTypeBox);
        baseRow.add(flavorBox);
        return baseRow;
    }

    private JPanel buildAddOnBox() {
        JPanel box = Theme.panel(new GridLayout(0, 2));
        box.setBorder(Theme.border("Add-ons (tick as many as you like)"));
        for (AddOn addOn : item.getAllowedAddOns()) {
            JCheckBox check = new JCheckBox(addOn.toString());
            check.setBackground(Theme.CREAM);
            check.setForeground(Theme.ESPRESSO);
            box.add(check);
            addOnChecks.add(check);
            addOnChoices.add(addOn);
        }
        if (addOnChecks.isEmpty()) {
            box.add(new JLabel("No add-ons for this item."));
        }
        return box;
    }

    private JPanel buildBottom() {
        JPanel bottom = Theme.panel(new BorderLayout(0, 8));
        bottom.add(buildQuantityRow(), BorderLayout.NORTH);
        bottom.add(buildButtons(), BorderLayout.SOUTH);
        return bottom;
    }

    // A caramel strip that stands out: "How many?" with a big number box between - and + buttons.
    private JPanel buildQuantityRow() {
        JLabel label = new JLabel("How many? (1-20)");
        label.setFont(Theme.TITLE_FONT);
        label.setForeground(Theme.CREAM);
        quantityField.setFont(Theme.TITLE_FONT);
        quantityField.setHorizontalAlignment(JTextField.CENTER);
        JButton minusButton = Theme.button("-");
        JButton plusButton = Theme.button("+");
        minusButton.setFont(Theme.TITLE_FONT);
        plusButton.setFont(Theme.TITLE_FONT);
        minusButton.addActionListener(e -> changeQuantity(-1));
        plusButton.addActionListener(e -> changeQuantity(1));
        JPanel strip = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        strip.setBackground(Theme.CARAMEL);
        strip.add(label);
        strip.add(minusButton);
        strip.add(quantityField);
        strip.add(plusButton);
        return strip;
    }

    // New line: Add to order / Cancel. Existing line: Update / Remove / Cancel.
    private JPanel buildButtons() {
        JPanel buttons = Theme.panel(new FlowLayout(FlowLayout.RIGHT));
        if (lineIndex < 0) {
            JButton addButton = Theme.button("Add to order");
            addButton.addActionListener(e -> addClicked());
            buttons.add(addButton);
        } else {
            JButton updateButton = Theme.button("Update");
            JButton removeButton = Theme.button("Remove from order");
            updateButton.addActionListener(e -> updateClicked());
            removeButton.addActionListener(e -> removeClicked());
            buttons.add(updateButton);
            buttons.add(removeButton);
        }
        JButton cancelButton = Theme.button("Cancel");
        cancelButton.addActionListener(e -> dispose());
        buttons.add(cancelButton);
        return buttons;
    }

    private JPanel row(String label, JComboBox<String> box) {
        JPanel row = Theme.panel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel(label));
        row.add(box);
        return row;
    }

    // ---------- Changing the choices ----------

    // A new base type was picked: show its flavors, or hide the flavor box if it has none.
    private void baseTypeChanged() {
        flavorBox.removeAllItems();
        String[] flavors = BobaBase.getFlavors((String) baseTypeBox.getSelectedItem());
        for (String flavor : flavors) {
            flavorBox.addItem(flavor);
        }
        flavorBox.setVisible(flavors.length > 0);
    }

    // The - and + buttons. They only change the number; Shop still checks it is 1-20.
    private void changeQuantity(int change) {
        int quantity = getChosenQuantity();
        if (quantity < 0) {
            quantity = 1;
        } else {
            quantity = quantity + change;
        }
        quantityField.setText("" + quantity);
    }

    // Copies an existing line's choices into the pop-up so the customer can change them.
    private void fillFrom(OrderLine line) {
        sizeBox.setSelectedItem(line.getSize());
        if (!line.getBase().isEmpty()) {
            String type = BobaBase.getTypeOf(line.getBase());
            baseTypeBox.setSelectedItem(type);
            String flavor = line.getBase().substring(0, line.getBase().length() - type.length()).trim();
            flavorBox.setSelectedItem(flavor);
        }
        for (int i = 0; i < addOnChecks.size(); i++) {
            addOnChecks.get(i).setSelected(line.getAddOns().contains(addOnChoices.get(i)));
        }
        quantityField.setText("" + line.getQuantity());
    }

    // ---------- Reading the choices ----------

    // "" if this item has no base (or none was picked), otherwise the full name, e.g. "Green Tea".
    private String getChosenBase() {
        if (!item.needsBase() || baseTypeBox.getSelectedIndex() == 0) {
            return "";
        }
        String flavor = "";
        if (flavorBox.isVisible()) {
            flavor = (String) flavorBox.getSelectedItem();
        }
        return BobaBase.getBaseName((String) baseTypeBox.getSelectedItem(), flavor);
    }

    private ArrayList<String> getChosenAddOnNames() {
        ArrayList<String> names = new ArrayList<String>();
        for (int i = 0; i < addOnChecks.size(); i++) {
            if (addOnChecks.get(i).isSelected()) {
                names.add(addOnChoices.get(i).getName());
            }
        }
        return names;
    }

    // The typed quantity, or -1 if it isn't a whole number (Shop then says it must be 1-20).
    private int getChosenQuantity() {
        // BEYOND CSC110: try/catch stops typing "abc" from crashing the app.
        try {
            return Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ---------- Buttons ----------

    private void addClicked() {
        String error = shop.addLine(item.getName(), (String) sizeBox.getSelectedItem(), getChosenBase(),
                getChosenAddOnNames(), getChosenQuantity());
        closeIfOk(error, ADDED);
    }

    private void updateClicked() {
        String error = shop.editLine(lineIndex, item.getName(), (String) sizeBox.getSelectedItem(),
                getChosenBase(), getChosenAddOnNames(), getChosenQuantity());
        closeIfOk(error, CHANGED);
    }

    private void removeClicked() {
        closeIfOk(shop.removeLine(lineIndex), CHANGED);
    }

    // Shows Shop's error and stays open, or remembers what happened and closes.
    private void closeIfOk(String error, String whatHappened) {
        if (!error.isEmpty()) {
            JOptionPane.showMessageDialog(this, error, "Can't do that", JOptionPane.ERROR_MESSAGE);
            return;
        }
        result = whatHappened;
        dispose();
    }
}
