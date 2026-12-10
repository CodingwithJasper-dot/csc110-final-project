import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// The customer's menu board: one cozy card per menu section, with a button for every item
// showing what it is and its price, e.g. "Meotte (Latte) — $4.00". Clicking an item opens its pop-up
// (through CustomerPanel). Unavailable items are greyed out and can't be clicked. Under the cards, right
// above the customer's order, a row of three smaller cards lists every add-on with its price.
// BEYOND CSC110: this class extends JPanel (inheritance) so it can be placed inside a window.
public class MenuBoardPanel extends JPanel {
    private Shop shop;
    private CustomerPanel customerPanel;
    private JPanel cardsArea = new JPanel(new GridLayout(2, 3, 6, 6));
    private JPanel addOnsArea = new JPanel(new GridLayout(1, 3, 6, 0));

    public MenuBoardPanel(Shop shop, CustomerPanel customerPanel) {
        this.shop = shop;
        this.customerPanel = customerPanel;
        setLayout(new BorderLayout(6, 4));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JLabel title = new JLabel("=^.^=   Java Nook Menu   =^.^=", SwingConstants.CENTER);
        title.setFont(Theme.MENU_TITLE_FONT);
        title.setForeground(Theme.ESPRESSO);
        add(title, BorderLayout.NORTH);
        cardsArea.setBackground(Theme.CREAM);
        add(cardsArea, BorderLayout.CENTER);
        addOnsArea.setBackground(Theme.CREAM);
        add(addOnsArea, BorderLayout.SOUTH);
    }

    // Rebuilds every card from the Shop's menu and add-ons.
    public void refresh() {
        cardsArea.removeAll();
        for (String section : MenuItem.SECTIONS) {
            cardsArea.add(buildCard(section));
        }
        addOnsArea.removeAll();
        for (String kind : AddOn.KINDS) {
            addOnsArea.add(buildAddOnCard(kind));
        }
        // BEYOND CSC110: revalidate and repaint tell Swing to lay out and redraw the new buttons.
        revalidate();
        repaint();
    }

    // One card listing every add-on of a kind with its price, titled with the sections it goes on,
    // e.g. "Popping boba (on Boba)". Customers can see all the extras before picking a drink.
    private JPanel buildAddOnCard(String kind) {
        // Two columns of names, so the card stays short.
        JPanel names = new JPanel(new GridLayout(0, 2));
        names.setBackground(Theme.LATTE);
        for (AddOn addOn : shop.getAddOns()) {
            if (addOn.getKind().equals(kind)) {
                JLabel label = new JLabel("  " + addOn.toString());
                label.setFont(Theme.MENU_FONT);
                label.setForeground(Theme.ESPRESSO);
                names.add(label);
            }
        }
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.LATTE);
        card.setBorder(Theme.border(kind + " add-ons (on " + getSectionsUsing(kind) + ")"));
        card.add(names, BorderLayout.NORTH);
        return card;
    }

    // The menu sections whose items allow this kind of add-on, e.g. "Coffee" or "Boba", each named once.
    private String getSectionsUsing(String kind) {
        String sections = "";
        for (MenuItem item : shop.getMenuItems()) {
            boolean usesKind = false;
            for (AddOn addOn : item.getAllowedAddOns()) {
                if (addOn.getKind().equals(kind)) {
                    usesKind = true;
                }
            }
            if (usesKind && !sections.contains(item.getSection())) {
                if (!sections.isEmpty()) {
                    sections = sections + ", ";
                }
                sections = sections + item.getSection();
            }
        }
        return sections;
    }



    // One section's card: a titled box with a button for each of its items, stacked at the top.
    private JPanel buildCard(String section) {
        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 2));
        buttons.setBackground(Theme.LATTE);
        for (MenuItem item : shop.getMenuItems()) {
            if (item.getSection().equals(section)) {
                buttons.add(buildItemButton(item));
            }
        }
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.LATTE);
        card.setBorder(Theme.border(section));
        card.add(buttons, BorderLayout.NORTH);
        return card;
    }

    private JButton buildItemButton(MenuItem item) {
        JButton button = new JButton(item.toString());
        button.setFont(Theme.MENU_FONT);
        button.setBackground(Theme.CREAM);
        button.setForeground(Theme.ESPRESSO);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.CARAMEL),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        button.setEnabled(item.isAvailable());
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> customerPanel.itemClicked(item));
        return button;
    }
}
