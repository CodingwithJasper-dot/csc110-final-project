import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// Staff screen for setting up the menu: add items and add-ons, allow add-ons on items,
// change prices, and mark items available or unavailable. Every change goes through Shop.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class MenuSetupPanel extends JPanel {
    private Shop shop;

    // BEYOND CSC110: a DefaultListModel holds the rows a JList shows; we refill it from the Shop.
    // One list (and its rows) per menu section, in the same order as MenuItem.SECTIONS.
    private ArrayList<DefaultListModel<MenuItem>> sectionData = new ArrayList<DefaultListModel<MenuItem>>();
    private ArrayList<JList<MenuItem>> sectionLists = new ArrayList<JList<MenuItem>>();
    private DefaultListModel<AddOn> coffeeExtraData = new DefaultListModel<AddOn>();
    private DefaultListModel<AddOn> poppingBobaData = new DefaultListModel<AddOn>();
    private DefaultListModel<AddOn> toppingData = new DefaultListModel<AddOn>();
    private JList<AddOn> coffeeExtraList = new JList<AddOn>(coffeeExtraData);
    private JList<AddOn> poppingBobaList = new JList<AddOn>(poppingBobaData);
    private JList<AddOn> toppingList = new JList<AddOn>(toppingData);
    private JLabel allowedLabel = new JLabel("Select a menu item to see its allowed add-ons.");

    private JTextField itemNameField = new JTextField(12);
    private JTextField itemPriceField = new JTextField(5);
    private JTextField plainNameField = new JTextField(10);
    private JComboBox<String> itemTypeBox = new JComboBox<String>(SizeSet.ITEM_TYPES);
    private JComboBox<String> sectionBox = new JComboBox<String>(MenuItem.SECTIONS);
    private JCheckBox availableBox = new JCheckBox("Available", true);
    private JTextField addOnNameField = new JTextField(12);
    private JTextField addOnPriceField = new JTextField(5);
    private JComboBox<String> addOnKindBox = new JComboBox<String>(AddOn.KINDS);

    public MenuSetupPanel(Shop shop) {
        this.shop = shop;
        setLayout(new BorderLayout(8, 8));
        add(buildFormsArea(), BorderLayout.NORTH);
        add(buildListsArea(), BorderLayout.CENTER);
        add(buildButtonsArea(), BorderLayout.SOUTH);
        refreshLists();
    }

    // ---------- Building the screen ----------

    private JPanel buildFormsArea() {
        JPanel forms = new JPanel(new BorderLayout());
        forms.add(buildItemForm(), BorderLayout.NORTH);
        forms.add(buildAddOnForm(), BorderLayout.SOUTH);
        return forms;
    }

    // One row with the new item's details and the Add item button.
    private JPanel buildItemForm() {
        JPanel itemForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        itemForm.setBorder(BorderFactory.createTitledBorder("Add menu item"));
        itemForm.add(new JLabel("Name:"));
        itemForm.add(itemNameField);
        itemForm.add(new JLabel("Plain name (e.g. Latte):"));
        itemForm.add(plainNameField);
        itemForm.add(new JLabel("Base price $:"));
        itemForm.add(itemPriceField);
        itemForm.add(new JLabel("What is it?"));
        itemForm.add(itemTypeBox);
        itemForm.add(new JLabel("Section:"));
        itemForm.add(sectionBox);
        itemForm.add(availableBox);
        JButton addItemButton = new JButton("Add item");
        itemForm.add(addItemButton);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        addItemButton.addActionListener(e -> addItemClicked());
        return itemForm;
    }

    private JPanel buildAddOnForm() {
        JPanel addOnForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addOnForm.setBorder(BorderFactory.createTitledBorder("Add add-on"));
        addOnForm.add(new JLabel("Name:"));
        addOnForm.add(addOnNameField);
        addOnForm.add(new JLabel("Price $:"));
        addOnForm.add(addOnPriceField);
        addOnForm.add(new JLabel("Kind:"));
        addOnForm.add(addOnKindBox);
        JButton addAddOnButton = new JButton("Add add-on");
        addOnForm.add(addAddOnButton);
        addAddOnButton.addActionListener(e -> addAddOnClicked());
        return addOnForm;
    }

    // The size set that matches the "What is it?" choice (ITEM_TYPES and ALL_SETS share an order).
    private String getChosenSizeSet() {
        return SizeSet.ALL_SETS[itemTypeBox.getSelectedIndex()];
    }

    // Left: one small box per menu section (Coffee, Energy & Refreshers, ..., Holiday).
    // Right: the add-ons, split by kind, next to the Sizes box. The allowed add-ons label runs along the bottom.
    private JPanel buildListsArea() {
        JPanel lists = new JPanel(new BorderLayout(8, 8));
        lists.add(buildSectionGrid(), BorderLayout.CENTER);
        JPanel rightSide = new JPanel(new GridLayout(1, 2, 8, 0));
        rightSide.add(buildAddOnColumn());
        rightSide.add(titledBox("Sizes", buildSizesList()));
        lists.add(rightSide, BorderLayout.EAST);
        lists.add(allowedLabel, BorderLayout.SOUTH);
        return lists;
    }

    // Makes one list per section, in the same order as MenuItem.SECTIONS, laid out 3 across and 2 down.
    private JPanel buildSectionGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 3, 6, 6));
        for (String section : MenuItem.SECTIONS) {
            DefaultListModel<MenuItem> data = new DefaultListModel<MenuItem>();
            JList<MenuItem> list = new JList<MenuItem>(data);
            // BEYOND CSC110: a selection listener runs whenever the staff member clicks a different row.
            list.addListSelectionListener(e -> menuListClicked(list));
            sectionData.add(data);
            sectionLists.add(list);
            grid.add(titledBox(section, new JScrollPane(list)));
        }
        return grid;
    }

    // Three stacked boxes, one per add-on kind, so it's clear which add-ons are which.
    private JPanel buildAddOnColumn() {
        coffeeExtraList.addListSelectionListener(e -> addOnListClicked(coffeeExtraList));
        poppingBobaList.addListSelectionListener(e -> addOnListClicked(poppingBobaList));
        toppingList.addListSelectionListener(e -> addOnListClicked(toppingList));

        JPanel column = new JPanel(new GridLayout(3, 1, 0, 4));
        column.add(titledBox("Coffee extras", new JScrollPane(coffeeExtraList)));
        column.add(titledBox("Popping boba", new JScrollPane(poppingBobaList)));
        column.add(titledBox("Drink toppings", new JScrollPane(toppingList)));
        column.setPreferredSize(new Dimension(240, 100));
        return column;
    }

    // Only one add-on can be selected at a time, so clicking one box clears the other two.
    private void addOnListClicked(JList<AddOn> clicked) {
        if (clicked.getSelectedValue() == null) {
            return;
        }
        if (clicked != coffeeExtraList) {
            coffeeExtraList.clearSelection();
        }
        if (clicked != poppingBobaList) {
            poppingBobaList.clearSelection();
        }
        if (clicked != toppingList) {
            toppingList.clearSelection();
        }
    }

    // The selected add-on from any of the three boxes, or null if none is selected.
    private AddOn getSelectedAddOn() {
        if (coffeeExtraList.getSelectedValue() != null) {
            return coffeeExtraList.getSelectedValue();
        }
        if (poppingBobaList.getSelectedValue() != null) {
            return poppingBobaList.getSelectedValue();
        }
        return toppingList.getSelectedValue();
    }

    // A read-only list of every kind of item and its sizes, e.g. "Bakery" then "   Mew  +$0.00".
    private JScrollPane buildSizesList() {
        String text = "";
        for (int i = 0; i < SizeSet.ALL_SETS.length; i++) {
            text = text + SizeSet.ITEM_TYPES[i] + "\n";
            String[] sizes = SizeSet.getSizes(SizeSet.ALL_SETS[i]);
            for (String size : sizes) {
                int upcharge = SizeSet.getUpcharge(SizeSet.ALL_SETS[i], size);
                text = text + "   " + size + "  +" + Money.format(upcharge) + "\n";
            }
        }
        JTextArea sizesArea = new JTextArea(text.trim());
        sizesArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(sizesArea);
        scroll.setPreferredSize(new Dimension(220, 100));
        return scroll;
    }

    // Wraps a list in a box with a title around its edge.
    private JPanel titledBox(String title, JScrollPane content) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createTitledBorder(title));
        box.add(content, BorderLayout.CENTER);
        return box;
    }

    // Only one menu item can be selected at a time, so clicking one box clears all the others.
    private void menuListClicked(JList<MenuItem> clicked) {
        if (clicked.getSelectedValue() != null) {
            for (JList<MenuItem> list : sectionLists) {
                if (list != clicked) {
                    list.clearSelection();
                }
            }
        }
        showAllowedAddOns();
    }

    // The selected menu item from any section box, or null if none is selected.
    private MenuItem getSelectedMenuItem() {
        for (JList<MenuItem> list : sectionLists) {
            if (list.getSelectedValue() != null) {
                return list.getSelectedValue();
            }
        }
        return null;
    }

    private JPanel buildButtonsArea() {
        JButton allowButton = new JButton("Allow add-on on item");
        JButton itemPriceButton = new JButton("Change item price");
        JButton addOnPriceButton = new JButton("Change add-on price");
        JButton availableButton = new JButton("Mark available / unavailable");
        allowButton.addActionListener(e -> allowClicked());
        itemPriceButton.addActionListener(e -> changeItemPriceClicked());
        addOnPriceButton.addActionListener(e -> changeAddOnPriceClicked());
        availableButton.addActionListener(e -> toggleAvailableClicked());
        JButton limitedButton = new JButton("Mark limited / not limited");
        limitedButton.addActionListener(e -> toggleLimitedClicked());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(allowButton);
        buttons.add(itemPriceButton);
        buttons.add(addOnPriceButton);
        buttons.add(availableButton);
        buttons.add(limitedButton);
        JButton saveButton = new JButton("Save shop");
        saveButton.addActionListener(e -> saveClicked());
        buttons.add(saveButton);
        return buttons;
    }

    // ---------- What each button does ----------

    // Writes the menu, add-ons and orders to the save file so they are back next time the app opens.
    // (Changes already show on the Customer tab without saving: both tabs share the one Shop.)
    private void saveClicked() {
        String error = ShopFile.save(shop, Main.SAVE_PATH);
        if (error.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Menu and orders saved.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        } else {
            showError(error);
        }
    }

    private void addItemClicked() {
        int price = Money.parse(itemPriceField.getText());
        String error = shop.addMenuItem(itemNameField.getText(), price,
                getChosenSizeSet(), (String) sectionBox.getSelectedItem(),
                availableBox.isSelected(), plainNameField.getText());
        if (showResult(error)) {
            itemNameField.setText("");
            itemPriceField.setText("");
            plainNameField.setText("");
        }
    }

    private void addAddOnClicked() {
        int price = Money.parse(addOnPriceField.getText());
        String error = shop.addAddOn(addOnNameField.getText(), price,
                (String) addOnKindBox.getSelectedItem());
        if (showResult(error)) {
            addOnNameField.setText("");
            addOnPriceField.setText("");
        }
    }

    private void allowClicked() {
        MenuItem item = getSelectedMenuItem();
        AddOn addOn = getSelectedAddOn();
        if (item == null || addOn == null) {
            showError("Select a menu item on the left and an add-on on the right first.");
            return;
        }
        showResult(shop.allowAddOn(item.getName(), addOn.getName()));
    }

    private void changeItemPriceClicked() {
        MenuItem item = getSelectedMenuItem();
        if (item == null) {
            showError("Select a menu item first.");
            return;
        }
        String typed = askForPrice("New base price for " + item.getName() + ":");
        if (typed != null) {
            showResult(shop.changeItemPrice(item.getName(), Money.parse(typed)));
        }
    }

    private void changeAddOnPriceClicked() {
        AddOn addOn = getSelectedAddOn();
        if (addOn == null) {
            showError("Select an add-on first.");
            return;
        }
        String typed = askForPrice("New price for " + addOn.getName() + ":");
        if (typed != null) {
            showResult(shop.changeAddOnPrice(addOn.getName(), Money.parse(typed)));
        }
    }

    private void toggleAvailableClicked() {
        MenuItem item = getSelectedMenuItem();
        if (item == null) {
            showError("Select a menu item first.");
            return;
        }
        showResult(shop.setAvailable(item.getName(), !item.isAvailable()));
    }

    private void toggleLimitedClicked() {
        MenuItem item = getSelectedMenuItem();
        if (item == null) {
            showError("Select a menu item first.");
            return;
        }
        showResult(shop.setLimited(item.getName(), !item.isLimited()));
    }

    // ---------- Helpers ----------

    // Shows the error if there is one; otherwise refreshes the lists. Returns true if it worked.
    private boolean showResult(String error) {
        if (!error.isEmpty()) {
            showError(error);
            return false;
        }
        refreshLists();
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't do that", JOptionPane.WARNING_MESSAGE);
    }

    // Returns what the staff member typed, or null if they clicked Cancel.
    private String askForPrice(String question) {
        return JOptionPane.showInputDialog(this, question);
    }

    // Rebuilds every list from the Shop, keeping the same things selected.
    // Each menu item goes in the box for its section.
    private void refreshLists() {
        MenuItem selectedItem = getSelectedMenuItem();
        refreshAddOnLists();
        for (DefaultListModel<MenuItem> data : sectionData) {
            data.clear();
        }
        for (MenuItem item : shop.getMenuItems()) {
            sectionData.get(sectionIndex(item.getSection())).addElement(item);
        }
        if (selectedItem != null) {
            sectionLists.get(sectionIndex(selectedItem.getSection())).setSelectedValue(selectedItem, true);
        }
        showAllowedAddOns();
    }

    // Position of a section in MenuItem.SECTIONS (0 if it isn't found, so nothing is lost).
    private int sectionIndex(String section) {
        for (int i = 0; i < MenuItem.SECTIONS.length; i++) {
            if (MenuItem.SECTIONS[i].equals(section)) {
                return i;
            }
        }
        return 0;
    }

    // Puts each add-on in the box for its kind, then re-selects the add-on that was selected.
    private void refreshAddOnLists() {
        AddOn selectedAddOn = getSelectedAddOn();
        coffeeExtraData.clear();
        poppingBobaData.clear();
        toppingData.clear();
        for (AddOn addOn : shop.getAddOns()) {
            if (addOn.getKind().equals(AddOn.POPPING_BOBA)) {
                poppingBobaData.addElement(addOn);
            } else if (addOn.getKind().equals(AddOn.TOPPING)) {
                toppingData.addElement(addOn);
            } else {
                coffeeExtraData.addElement(addOn);
            }
        }
        if (selectedAddOn != null && selectedAddOn.getKind().equals(AddOn.POPPING_BOBA)) {
            poppingBobaList.setSelectedValue(selectedAddOn, true);
        } else if (selectedAddOn != null && selectedAddOn.getKind().equals(AddOn.TOPPING)) {
            toppingList.setSelectedValue(selectedAddOn, true);
        } else if (selectedAddOn != null) {
            coffeeExtraList.setSelectedValue(selectedAddOn, true);
        }
    }

    private void showAllowedAddOns() {
        MenuItem item = getSelectedMenuItem();
        if (item == null) {
            allowedLabel.setText("Select a menu item to see its allowed add-ons.");
            return;
        }
        String text = "Allowed on " + item.getName() + ": ";
        if (item.getAllowedAddOns().isEmpty()) {
            text = text + "none";
        }
        for (int i = 0; i < item.getAllowedAddOns().size(); i++) {
            if (i > 0) {
                text = text + ", ";
            }
            text = text + item.getAllowedAddOns().get(i).getName();
        }
        allowedLabel.setText(text + "   (sizes: " + SizeSet.getSizesText(item.getSizeSet()) + ", section: " + item.getSection() + ")");
    }
}
