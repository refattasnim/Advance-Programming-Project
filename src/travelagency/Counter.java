// ============================================================================
// FILE : Counter.java
// ROLE : The "- 2 +" box used for the number of seats and rooms.
//        It is drawn by hand (paintComponent); the left part of a click gives -1, the right part +1.
// KEY POINTS:
//   - The maximum is set from the live availability (setMax), so more than what is left cannot be chosen
// ============================================================================
package travelagency;

// Imports: swing = JComponent, awt = drawing, MouseAdapter / MouseEvent = react to mouse clicks.
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// JComponent = an empty component. We paint everything ourselves.
public class Counter extends JComponent {
    // value = the number shown, min / max = the smallest and largest allowed number.
    private int value, min, max;
    // What to do when the number changes. The page sets it; the default does nothing.
    private Runnable onChange = () -> { };

    public Counter(int value, int min, int max) {
        this.min = min;
        this.max = max;
        // Keep the start value between min and max.
        this.value = Math.max(min, Math.min(max, value));
        // Fixed size of the box (138 x 40 pixels).
        setPreferredSize(new Dimension(138, 40));
        setMinimumSize(new Dimension(138, 40));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(true);   // so the cursor can be sent here when this counter is the wrong one
        addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
        });
        // Click handling: the left 42 pixels = minus, the right 42 pixels = plus.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (e.getX() < 42) change(-1);
                else if (e.getX() > getWidth() - 42) change(1);
            }
        });
    }

    // The current number, and a way for the page to register its "number changed" action.
    public int getValue() { return value; }
    public void onChange(Runnable r) { onChange = r; }

    // Set the number from the program (not by a click). It stays between min and max.
    public void setValue(int v) {
        v = Math.max(min, Math.min(max, v));
        if (v == value) return;
        value = v;
        repaint();
    }

    // ============================================================
    // LOGIC: Limit of seats / rooms
    //   The maximum of the  - 2 +  buttons is the number still available (set from availability()),
    //   so more than what is left cannot be chosen.
    // ============================================================
    public void setMax(int newMax) {
        max = Math.max(min, newMax);
        if (value > max) { value = max; onChange.run(); }
        repaint();
    }

    // Called by a click: d = -1 or +1. The result stays between min and max.
    // Nothing happens if the number did not change.
    private void change(int d) {
        int v = Math.max(min, Math.min(max, value + d));
        if (v == value) return;
        value = v;
        UI.setError(this, false);   // red marker goes away when the person changes the number
        repaint();
        onChange.run();
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Draw the white rounded box with its border (red if wrong, blue if it has the cursor).
        Graphics2D g2 = UI.g2(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        boolean bad = UI.hasError(this);
        g2.setColor(bad ? UI.RED : isFocusOwner() ? UI.PRIMARY : UI.BORDER);
        g2.setStroke(new BasicStroke(bad ? 2f : 1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setStroke(new BasicStroke(1f));

        // The - button is grey at the minimum, the + button is grey at the maximum.
        boolean canMinus = value > min, canPlus = value < max;
        drawBtn(g2, 4, "minus", canMinus);
        drawBtn(g2, w - 4 - (h - 8), "plus", canPlus);

        // Draw the number in the middle of the box.
        g2.setFont(UI.font(Font.BOLD, 18));
        g2.setColor(UI.DARK);
        FontMetrics fm = g2.getFontMetrics();
        String t = String.valueOf(value);
        g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }

    // Draws one round button (minus or plus) with its icon.
    private void drawBtn(Graphics2D g2, int x, String icon, boolean enabled) {
        int d = getHeight() - 8;
        g2.setColor(enabled ? UI.LIGHT : new Color(0xF0F4F7));
        g2.fillOval(x, 4, d, d);
        Icons.draw(g2, icon, x + (d - 16) / 2.0, 4 + (d - 16) / 2.0, 16,
                enabled ? UI.PRIMARY : new Color(0xB7C4CE));
    }
}
