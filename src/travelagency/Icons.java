// ============================================================================
// FILE : Icons.java
// ROLE : Draws the small vector icons (home, plane, search, bus ...) with lines and curves, no image files needed.
// KEY POINTS:
//   - Every icon is designed on a 24 x 24 grid and scaled to the wanted size
// ============================================================================
package travelagency;

// Imports: Icon = the Swing icon type, java.awt.geom = lines, ellipses and paths for the drawings.
import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

// ============================================================
// DESIGN ONLY (no business logic): draws the small vector icons (home, search, plane ...).
// ============================================================
public class Icons {
    // Returns a small Icon object that can be put on a button or label. The drawing itself is done by draw().
    public static Icon icon(String name, int size, Color color) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                draw((Graphics2D) g, name, x, y, size, color);
            }
            public int getIconWidth()  { return size; }
            public int getIconHeight() { return size; }
        };
    }

    // Draws the icon called "name" at (x, y) with the given size and color.
    public static void draw(Graphics2D g0, String name, double x, double y, double size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        // Scale the 24 x 24 design to the wanted size.
        g.scale(size / 24.0, size / 24.0);
        g.setColor(color);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // One case per icon. The strings are the names used by the pages ("home", "plane", "search" ...).
        switch (name) {
            case "home": {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 9); p.lineTo(12, 2); p.lineTo(21, 9); p.lineTo(21, 20);
                p.quadTo(21, 22, 19, 22); p.lineTo(5, 22); p.quadTo(3, 22, 3, 20); p.closePath();
                g.draw(p);
                g.draw(poly(9, 22, 9, 12, 15, 12, 15, 22));
                break;
            }
            case "plane": {
                g.draw(new Line2D.Double(22, 2, 11, 13));
                Path2D p = poly(22, 2, 15, 22, 11, 13, 2, 9);
                p.closePath();
                g.draw(p);
                break;
            }
            case "search": {
                g.draw(new Ellipse2D.Double(3, 3, 16, 16));
                g.draw(new Line2D.Double(21, 21, 16.65, 16.65));
                break;
            }
            case "exit": {
                Path2D p = new Path2D.Double();
                p.moveTo(9, 21); p.lineTo(5, 21); p.quadTo(3, 21, 3, 19); p.lineTo(3, 5);
                p.quadTo(3, 3, 5, 3); p.lineTo(9, 3);
                g.draw(p);
                g.draw(poly(16, 17, 21, 12, 16, 7));
                g.draw(new Line2D.Double(21, 12, 9, 12));
                break;
            }
            case "printer": {
                g.draw(poly(6, 9, 6, 2, 18, 2, 18, 9));
                Path2D p = new Path2D.Double();
                p.moveTo(6, 18); p.lineTo(4, 18); p.quadTo(2, 18, 2, 16); p.lineTo(2, 11);
                p.quadTo(2, 9, 4, 9); p.lineTo(20, 9); p.quadTo(22, 9, 22, 11); p.lineTo(22, 16);
                p.quadTo(22, 18, 20, 18); p.lineTo(18, 18);
                g.draw(p);
                g.draw(new Rectangle2D.Double(6, 14, 12, 8));
                break;
            }
            case "pin": {
                Path2D p = new Path2D.Double();
                p.moveTo(21, 10);
                p.curveTo(21, 17, 12, 23, 12, 23);
                p.curveTo(12, 23, 3, 17, 3, 10);
                p.append(new Arc2D.Double(3, 1, 18, 18, 180, -180, Arc2D.OPEN), true);
                g.draw(p);
                g.draw(new Ellipse2D.Double(9, 7, 6, 6));
                break;
            }
            case "brief": {
                g.draw(new RoundRectangle2D.Double(2, 7, 20, 14, 4, 4));
                Path2D p = new Path2D.Double();
                p.moveTo(16, 21); p.lineTo(16, 5); p.quadTo(16, 3, 14, 3); p.lineTo(10, 3);
                p.quadTo(8, 3, 8, 5); p.lineTo(8, 21);
                g.draw(p);
                break;
            }
            case "check": {
                Path2D p = new Path2D.Double();
                p.moveTo(22, 11.08); p.lineTo(22, 12);
                p.append(new Arc2D.Double(2, 2, 20, 20, 0, -294, Arc2D.OPEN), true);
                g.draw(p);
                g.draw(poly(22, 4, 12, 14.01, 9, 11.01));
                break;
            }
            case "arrow-right": {
                g.draw(new Line2D.Double(4, 12, 20, 12));
                g.draw(poly(13, 5, 20, 12, 13, 19));
                break;
            }
            case "arrow-left": {
                g.draw(new Line2D.Double(20, 12, 4, 12));
                g.draw(poly(11, 5, 4, 12, 11, 19));
                break;
            }
            case "chevron-down": {
                g.draw(poly(5, 9, 12, 16, 19, 9));
                break;
            }
            case "calendar": {
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 18, 4, 4));
                g.draw(new Line2D.Double(3, 10, 21, 10));
                g.draw(new Line2D.Double(8, 2, 8, 6));
                g.draw(new Line2D.Double(16, 2, 16, 6));
                break;
            }
            case "chevron-left": {
                g.draw(poly(15, 5, 8, 12, 15, 19));
                break;
            }
            case "chevron-right": {
                g.draw(poly(9, 5, 16, 12, 9, 19));
                break;
            }
            case "bus": {
                g.draw(new RoundRectangle2D.Double(3, 3, 18, 15, 4, 4));
                g.draw(new Line2D.Double(3, 11, 21, 11));
                g.draw(new Line2D.Double(3, 18, 3, 21));
                g.draw(new Line2D.Double(21, 18, 21, 21));
                g.fill(new Ellipse2D.Double(6.5, 13.5, 2.2, 2.2));
                g.fill(new Ellipse2D.Double(15.3, 13.5, 2.2, 2.2));
                break;
            }
            case "train": {
                g.draw(new RoundRectangle2D.Double(5, 2, 14, 16, 5, 5));
                g.draw(new Line2D.Double(5, 11, 19, 11));
                g.draw(new Line2D.Double(8, 18, 5, 22));
                g.draw(new Line2D.Double(16, 18, 19, 22));
                g.fill(new Ellipse2D.Double(8, 13.5, 2.2, 2.2));
                g.fill(new Ellipse2D.Double(13.8, 13.5, 2.2, 2.2));
                break;
            }
            case "bed": {
                g.draw(new Line2D.Double(3, 4, 3, 20));
                g.draw(new Line2D.Double(3, 16, 21, 16));
                g.draw(new Line2D.Double(21, 16, 21, 20));
                g.draw(poly(3, 11, 21, 11, 21, 16));
                g.draw(new RoundRectangle2D.Double(6, 7, 5, 4, 2, 2));
                break;
            }
            case "hotel": {
                g.draw(new RoundRectangle2D.Double(4, 3, 16, 18, 2, 2));
                g.draw(new Line2D.Double(9, 21, 9, 16));
                g.draw(new Line2D.Double(15, 21, 15, 16));
                g.draw(new Line2D.Double(9, 8, 9.01, 8));
                g.draw(new Line2D.Double(15, 8, 15.01, 8));
                g.draw(new Line2D.Double(9, 12, 9.01, 12));
                g.draw(new Line2D.Double(15, 12, 15.01, 12));
                break;
            }
            case "minus": {
                g.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            }
            case "plus": {
                g.draw(new Line2D.Double(5, 12, 19, 12));
                g.draw(new Line2D.Double(12, 5, 12, 19));
                break;
            }
            default:
                break;
        }
        g.dispose();
    }

    // Helper: a path that joins the given points (x1, y1, x2, y2 ...) with straight lines.
    private static Path2D poly(double... pts) {
        Path2D p = new Path2D.Double();
        p.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) p.lineTo(pts[i], pts[i + 1]);
        return p;
    }
}
