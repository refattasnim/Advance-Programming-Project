// ============================================================================
// FILE : Widgets.java
// ROLE : Small reusable Swing parts used by every page: Column, RoundPanel, Card, RoundButton, TileButton.
//        Design only, there is no booking logic here.
// KEY POINTS:
//   - Each class draws itself in paintComponent() with rounded shapes
//   - Several small classes in one file is allowed when they are not public
// ============================================================================
package travelagency;

// Small reusable Swing widgets used by every page.
//   Column      - a vertical stack of components (put(component, gapBelow))
//   RoundPanel  - a panel with rounded corners
//   Card        - a white RoundPanel with a title (used for each page's main box)
//   RoundButton - a rounded coloured button
//   TileButton  - the big square menu button on the dashboard
// Imports: swing = components, EmptyBorder = empty space around a component, awt = layouts and drawing.
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// ---- Column ----
// ============================================================
// DESIGN ONLY (no business logic): small Swing parts (Column, RoundPanel, Card, RoundButton, TileButton). Only the look.
// ============================================================
// Column: stacks components vertically (GridBagLayout).
// put(component, gap) adds a component below the previous one, with "gap" pixels of space under it.
class Column extends JPanel {
    // The number of the next row.
    private int row = 0;

    public Column() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public Column put(JComponent c, int gap) {
        // The rules for this row: column 0, next row, stretch horizontally, stick to the top-left, gap below.
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row++;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(0, 0, gap, 0);
        add(c, g);
        return this;
    }
}

// ---- RoundPanel ----
// RoundPanel: a panel drawn as a filled rounded rectangle, with an optional border line.
class RoundPanel extends JPanel {
    // fill = background color, line = border color (null = no border), radius = how round the corners are.
    protected final Color fill, line;
    protected final int radius;

    public RoundPanel(Color fill, Color line, int radius) {
        this.fill = fill;
        this.line = line;
        this.radius = radius;
        setOpaque(false);
    }

    // Swing calls paintComponent() whenever the panel must be drawn. We paint our rounded rectangle ourselves.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
        if (line != null) {
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius * 2, radius * 2);
        }
        g2.dispose();
    }
}

// ---- Card ----
// Card: a white rounded box with a title and an optional subtitle.
// Pages add their content into card.body.
class Card extends RoundPanel {
    // body = the column inside the card where the page adds its components.
    public final Column body = new Column();

    public Card(String title, String sub) {
        super(Color.WHITE, UI.BORDER, 16);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 25, 19, 25));
        add(body, BorderLayout.CENTER);
        // The title and the subtitle are added only when they are given.
        if (title != null) body.put(UI.heading(title, 19, UI.DARK), sub != null ? 4 : 14);
        if (sub != null) body.put(UI.label(sub, Font.PLAIN, 13, UI.MUTED), 14);
    }
}

// ---- RoundButton ----
// RoundButton: a rounded colored button with an optional icon.
// bg = normal color, hoverBg = color while the mouse is over it.
class RoundButton extends JButton {
    private final Color bg, hoverBg;

    public RoundButton(String text, String iconName, Color bg, Color hoverBg, Color fg) {
        super(text);
        this.bg = bg;
        this.hoverBg = hoverBg;
        setForeground(fg);
        setFont(UI.buttonFont(15));
        if (iconName != null) {
            setIcon(Icons.icon(iconName, 16, fg));
            setIconTextGap(8);
        }
        UI.flat(this);
        setBorder(new EmptyBorder(11, 24, 11, 24));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // The width is calculated from the text (and icon), so the text is never cut off.
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        String t = getText();
        if (t != null && !t.isEmpty()) {
            Insets in = getInsets();
            int w = (int) Math.ceil(getFont().getStringBounds(t, UI.FRC).getWidth()) + in.left + in.right;
            if (getIcon() != null) w += getIcon().getIconWidth() + getIconTextGap();
            d.width = w;
        }
        return d;
    }

    // Draw the rounded background first, then let JButton draw the text and icon on top.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        g2.setColor(getModel().isRollover() ? hoverBg : bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g2.dispose();
        Graphics2D tg = UI.g2(g);
        super.paintComponent(tg);
        tg.dispose();
    }
}

// ---- TileButton ----
// TileButton: the big square menu button of the dashboard (icon, title and a small text under it).
class TileButton extends JButton {
    private final String icon, title, small;

    public TileButton(String icon, String title, String small) {
        this.icon = icon;
        this.title = title;
        this.small = small;
        UI.flat(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(200, 124));
        setMinimumSize(new Dimension(120, 124));   // can shrink on a narrow window, but never loses its height
    }

    // Draws the tile: rounded box (blue border on mouse-over), icon circle, title and small text.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        int w = getWidth(), h = getHeight();
        boolean hov = getModel().isRollover();
        g2.setColor(hov ? UI.HOVER : Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 32, 32);
        g2.setColor(hov ? UI.PRIMARY : UI.BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 32, 32);

        g2.setColor(UI.LIGHT);
        g2.fillRoundRect((w - 48) / 2, 14, 48, 48, 24, 24);
        Icons.draw(g2, icon, (w - 22) / 2.0, 14 + 13, 22, UI.PRIMARY);

        g2.setFont(UI.buttonFont(16));
        g2.setColor(UI.DARK);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (w - fm.stringWidth(title)) / 2, 88);
        g2.setFont(UI.font(Font.PLAIN, 13));
        g2.setColor(UI.MUTED);
        fm = g2.getFontMetrics();
        g2.drawString(small, (w - fm.stringWidth(small)) / 2, 107);
        g2.dispose();
    }
}
