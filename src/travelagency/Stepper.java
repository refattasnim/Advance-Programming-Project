// ============================================================================
// FILE : Stepper.java
// ROLE : The 3-circle progress bar: Customer details - Trip details - Confirmation.
// KEY POINTS:
//   - Design only, there is no booking logic here
//   - Green circle with a tick = finished, blue = current step, light = still to come
// ============================================================================
package travelagency;

// Imports: swing = JComponent, awt = colors and drawing, awt.geom = lines for the tick mark.
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// ============================================================
// DESIGN ONLY (no business logic): the 3-circle progress bar (Customer - Trip - Confirm).
// ============================================================
public class Stepper extends JComponent {
    // The three step names shown under the circles.
    private static final String[] LABELS = {"Customer details", "Trip details", "Confirmation"};
    // phase = the step we are on now: 0 = Customer, 1 = Trip, 2 = Confirmation.
    private final int phase;

    public Stepper(int phase) {
        this.phase = phase;
        setPreferredSize(new Dimension(100, 72));
    }

    // Draws a white rounded bar with 3 circles.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        int w = getWidth(), h = getHeight();
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 32, 32);
        g2.setColor(UI.BORDER);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 32, 32);

        // One circle per step (k = 0, 1, 2).
        for (int k = 0; k < 3; k++) {
            int cx = (int) ((k + 0.5) * w / 3);
            int cy = 26;
            // fin = this step is already finished, on = this is the current step.
            boolean fin = k < phase, on = k == phase;

            g2.setColor(fin ? UI.GREEN : on ? UI.PRIMARY : UI.LIGHT);
            g2.fillOval(cx - 16, cy - 16, 32, 32);

            // A finished step shows a white tick. The other steps show their number.
            if (fin) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new Line2D.Double(cx - 6, cy, cx - 2, cy + 4));
                g2.draw(new Line2D.Double(cx - 2, cy + 4, cx + 6, cy - 4));
            } else {
                g2.setColor(on ? Color.WHITE : UI.PRIMARY);
                g2.setFont(UI.font(Font.BOLD, 14));
                String n = String.valueOf(k + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(n, cx - fm.stringWidth(n) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
            }

            g2.setStroke(new BasicStroke(1f));
            g2.setFont(UI.font(on ? Font.BOLD : Font.PLAIN, 13));
            g2.setColor(on || fin ? UI.DARK : new Color(0x8497A6));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(LABELS[k], cx - fm.stringWidth(LABELS[k]) / 2, 63);
        }
        g2.dispose();
    }
}
