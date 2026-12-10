// ============================================================================
// FILE : ChoiceTile.java
// ROLE : The big clickable Bus / Train / Plane card on the trip page.
// KEY POINTS:
//   - Shows the price per seat and "x seats left" or "Sold out"
//   - The click logic is in TripStep.chooseVehicle(); this class only draws the card
// ============================================================================
package travelagency;

// Imports: swing = JButton, awt = colors and drawing.
import javax.swing.*;
import java.awt.*;

// ============================================================
// DESIGN ONLY (no business logic): the big clickable Bus / Train / Plane card. The logic is in TripStep.chooseVehicle().
// ============================================================
public class ChoiceTile extends JButton {
    // icon = icon name, title = vehicle name (Bus / Train / Plane), price = text like "500 BDT / seat".
    private final String icon, title, price;
    // info = the text at the bottom ("12 seats left" or "Sold out").
    // selected = chosen by the person, soldOut = it cannot be chosen.
    private String info = "";
    private boolean selected, soldOut;

    public ChoiceTile(String icon, String title, String price) {
        this.icon = icon;
        this.title = title;
        this.price = price;
        UI.flat(this);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(150, 104));
        setMinimumSize(new Dimension(100, 104));   // can shrink on a narrow window, but never loses its height
    }

    // Called by TripStep when the person picks this vehicle (or another one).
    public void setSelectedTile(boolean s) { selected = s; repaint(); }

    // Called by TripStep after the availability check. A sold-out tile shows a normal arrow cursor instead of the hand.
    public void setInfo(String text, boolean soldOut) {
        this.info = text;
        this.soldOut = soldOut;
        setCursor(Cursor.getPredefinedCursor(soldOut ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
        repaint();
    }

    // Used by TripStep.chooseVehicle() to ignore clicks on a sold-out vehicle.
    public boolean isSoldOut() { return soldOut; }

    // Draws the card: grey when sold out, light blue when selected, red border when it is the wrong box,
    // then the icon, name, price and seats left.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        int w = getWidth(), h = getHeight();
        boolean hov = getModel().isRollover() && !soldOut;

        g2.setColor(soldOut ? new Color(0xF5F7F9) : selected ? new Color(0xEAF5FA) : hov ? UI.HOVER : Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 28, 28);
        boolean bad = UI.hasError(this);
        boolean thick = selected || bad;
        g2.setColor(bad ? UI.RED : selected ? UI.PRIMARY : hov ? new Color(0xA9BDCB) : UI.BORDER);
        g2.setStroke(new BasicStroke(thick ? 2f : 1f));
        g2.drawRoundRect(thick ? 1 : 0, thick ? 1 : 0, w - (thick ? 3 : 1), h - (thick ? 3 : 1), 28, 28);

        Color ic = soldOut ? new Color(0xA9B6C0) : UI.PRIMARY;
        g2.setColor(soldOut ? new Color(0xE9EEF2) : selected ? UI.PRIMARY : UI.LIGHT);
        g2.fillRoundRect(14, 14, 38, 38, 20, 20);
        Icons.draw(g2, icon, 14 + 9, 14 + 9, 20, selected ? Color.WHITE : ic);

        if (selected) {
            g2.setColor(UI.PRIMARY);
            g2.fillOval(w - 34, 14, 20, 20);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(w - 29, 24, w - 26, 27);
            g2.drawLine(w - 26, 27, w - 20, 20);
        }

        g2.setFont(UI.font(Font.BOLD, 16));
        g2.setColor(soldOut ? UI.MUTED : UI.DARK);
        g2.drawString(title, 62, 30);
        g2.setFont(UI.font(Font.PLAIN, 13));
        g2.setColor(UI.MUTED);
        g2.drawString(price, 62, 48);

        g2.setFont(UI.font(Font.BOLD, 13));
        g2.setColor(soldOut ? UI.RED : UI.GREEN);
        g2.drawString(info, 16, h - 16);
        g2.dispose();
    }
}
