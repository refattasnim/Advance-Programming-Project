// ============================================================================
// FILE : GradientPanel.java
// ROLE : A panel with a blue gradient background and thin decorative circles (used for the banner and the logo).
// KEY POINTS:
//   - Design only, there is no booking logic here
// ============================================================================
package travelagency;

// Imports: swing = JPanel, awt = colors and drawing, awt.geom = rounded rectangle shape.
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

// ============================================================
// DESIGN ONLY (no business logic): blue gradient + circles behind the page title (hero banner).
// ============================================================
public class GradientPanel extends JPanel {
    // colors + stops = the gradient colors and the place of each color (0 = start, 1 = end).
    // radius = how round the corners are, rings = decoration style.
    private final Color[] colors;
    private final float[] stops;
    private final int radius;
    private final int rings;

    public GradientPanel(Color[] colors, float[] stops, int radius, int rings) {
        this.colors = colors;
        this.stops = stops;
        this.radius = radius;
        this.rings = rings;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UI.g2(g);
        int w = getWidth(), h = getHeight();
        // A rounded rectangle that is filled with the gradient.
        Shape shape = new RoundRectangle2D.Float(0, 0, w, h, radius * 2, radius * 2);
        // A linear gradient: the color slowly changes from the first to the last color.
        g2.setPaint(new LinearGradientPaint(w * 0.25f, 0, w * 0.75f, h, stops, colors));
        g2.fill(shape);
        // Keep the circles inside the rounded rectangle.
        g2.clip(shape);
        // rings == 1: two thin circles (banner decoration), rings == 2: one small circle, 0: none.
        if (rings == 1) {
            g2.setColor(new Color(130, 205, 235, 60));
            g2.drawOval((int) (w * 0.88) - 170, -170, 340, 340);
            g2.setColor(new Color(130, 205, 235, 44));
            g2.drawOval((int) (w * 0.06), h - 120, 240, 240);
        } else if (rings == 2) {
            g2.setColor(new Color(255, 255, 255, 50));
            g2.drawOval(w - 80, -40, 110, 110);
        }
        g2.dispose();
    }
}
