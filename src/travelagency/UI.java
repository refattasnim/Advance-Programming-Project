// ============================================================================
// FILE : UI.java
// ROLE : Design helper class: colors, fonts and ready-made components (text box, buttons, drop-down, message box).
//        There is no booking logic here, only the look of the program.
// KEY POINTS:
//   - Every page uses these helpers, so the whole program looks the same
//   - Change a color in the constants below and the whole program changes
// ============================================================================
package travelagency;

// Imports: swing = components, border classes = lines and space around components,
// awt = colors, fonts and drawing, FocusAdapter = react when a box gets or loses the cursor.
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.font.FontRenderContext;

// ============================================================
// DESIGN ONLY (no business logic): colors, fonts, rounded buttons, text boxes. Only the look of the program.
// ============================================================
public class UI {
    // Color theme (ocean blue + sunset orange). Written as hexadecimal RGB codes, for example 0x0B5C7A.
    public static final Color BG      = new Color(0xF2F6F9);
    public static final Color PRIMARY  = new Color(0x0B5C7A);
    public static final Color DARK    = new Color(0x08334A);
    public static final Color BORDER  = new Color(0xD8E3EA);
    public static final Color TEXT    = new Color(0x1F2D3A);
    public static final Color MUTED   = new Color(0x62778A);
    public static final Color LIGHT   = new Color(0xE4F0F6);
    public static final Color ACCENT  = new Color(0xF6A94A);
    public static final Color ACCENT2 = new Color(0xE48A1E);
    public static final Color HOVER   = new Color(0xF7FAFC);
    public static final Color GREEN   = new Color(0x2e8b57);
    public static final Color RED     = new Color(0xC0392B);

    // The font family: "Segoe UI" if this computer has it, otherwise the standard sans-serif font.
    private static final String FAMILY = pickFamily();

    // Used to measure how wide a text will be, so labels and buttons are never too narrow.
    static final FontRenderContext FRC = new FontRenderContext(null, true, true);

    // Looks through the installed fonts and returns Segoe UI if it exists.
    private static String pickFamily() {
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (f.equals("Segoe UI")) return f;
        }
        return Font.SANS_SERIF;
    }

    // Ready-made fonts and labels, so every page uses the same sizes and styles.
    public static Font font(int style, int size) {
        return new Font(FAMILY, style, size);
    }

    public static Font headingFont(int size) {
        return font(Font.BOLD, size);
    }

    public static Font buttonFont(int size) {
        return font(Font.BOLD, size);
    }

    public static JLabel heading(String text, int size, Color color) {
        JLabel l = new SmoothLabel(text);
        l.setFont(headingFont(size));
        l.setForeground(color);
        return l;
    }

    // Makes a "pen" (Graphics2D) with smooth edges and smooth text. Every custom drawing starts with this.
    public static Graphics2D g2(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new SmoothLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    // The name "Travel" + "Agency" in two colors.
    public static JPanel brand(int size, Color c1, Color c2) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(heading("Travel", size, c1));
        p.add(heading("Agency", size, c2));
        return p;
    }

    // Puts a component at the left side, so it does not stretch across the whole width.
    public static JPanel left(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    // Puts components side by side with a gap between them.
    public static JPanel row(int gap, JComponent... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        for (int i = 0; i < comps.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(gap));
            p.add(comps[i]);
        }
        return p;
    }

    // ============================================================
    // LOGIC: Red "wrong box" marker
    //   setError(box, true) paints the box border red. It goes away by itself when the person
    //   starts typing (text box), picks something (combo / date / tile) or presses - + (counter).
    //   Used by CustomerStep and TripStep to show WHICH box is wrong.
    // ============================================================
    public static void setError(JComponent c, boolean on) {
        c.putClientProperty("error", on ? Boolean.TRUE : null);
        if (c instanceof JTextField) setFieldBorder((JTextField) c, fieldColor((JTextField) c));
        c.repaint();
    }

    // true if the box is currently marked red.
    public static boolean hasError(JComponent c) {
        return Boolean.TRUE.equals(c.getClientProperty("error"));
    }

    // Border color of a text box: red = wrong, blue = has the cursor, grey = normal.
    private static Color fieldColor(JTextField f) {
        return hasError(f) ? RED : f.isFocusOwner() ? PRIMARY : BORDER;
    }

    // Grey example text inside an empty box, e.g. name@gmail.com
    public static void setPlaceholder(JTextField f, String text) {
        f.putClientProperty("placeholder", text);
        f.repaint();
    }

    // Marks "mark" red and puts the cursor in "cursor", after the page is built (see focusLater).
    public static void markAndFocusLater(JComponent mark, JComponent cursor) {
        setError(mark, true);
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(() -> setError(mark, true)));
        focusLater(cursor);
    }

    // Puts the cursor in a box and scrolls it into view. Runs after the page is built and laid out
    // (two invokeLater: the second one runs after MainFrame.scrollTop(), which would scroll back to the top).
    public static void focusLater(JComponent c) {
        SwingUtilities.invokeLater(() -> SwingUtilities.invokeLater(() -> {
            c.requestFocusInWindow();
            c.scrollRectToVisible(new Rectangle(-8, -8, c.getWidth() + 16, c.getHeight() + 16));
        }));
    }

    // A text box with a rounded border, a grey hint text (placeholder) and the red-marker behaviour.
    public static JTextField textField() {
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = g2(g);
                super.paintComponent(g2);
                Object hint = getClientProperty("placeholder");
                if (hint != null && getText().isEmpty()) {
                    // grey example text, shown while the box is empty
                    g2.setFont(getFont());
                    g2.setColor(new Color(0xA9B6C0));
                    FontMetrics fm = g2.getFontMetrics();
                    Insets in = getInsets();
                    int y = in.top + (getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString((String) hint, in.left, y);
                }
                g2.dispose();
            }
        };
        f.setFont(font(Font.PLAIN, 17));
        f.setForeground(TEXT);
        setFieldBorder(f, BORDER);

        // The border turns blue when the box gets the cursor and grey when it loses it (red stays red).
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { setFieldBorder(f, hasError(f) ? RED : PRIMARY); }
            public void focusLost(FocusEvent e)   { setFieldBorder(f, hasError(f) ? RED : BORDER); }
        });
        // typing in a red box makes the red go away (only a real key press, not a program change)
        f.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (!hasError(f)) return;
                int k = e.getKeyCode();
                boolean ctrl = e.isControlDown() || e.isMetaDown();
                boolean skip = k == java.awt.event.KeyEvent.VK_ENTER || k == java.awt.event.KeyEvent.VK_TAB
                        || k == java.awt.event.KeyEvent.VK_SHIFT || k == java.awt.event.KeyEvent.VK_CONTROL
                        || k == java.awt.event.KeyEvent.VK_ALT || k == java.awt.event.KeyEvent.VK_META
                        || k == java.awt.event.KeyEvent.VK_ESCAPE || k == java.awt.event.KeyEvent.VK_CAPS_LOCK
                        || k == java.awt.event.KeyEvent.VK_LEFT || k == java.awt.event.KeyEvent.VK_RIGHT
                        || k == java.awt.event.KeyEvent.VK_UP || k == java.awt.event.KeyEvent.VK_DOWN
                        || k == java.awt.event.KeyEvent.VK_HOME || k == java.awt.event.KeyEvent.VK_END
                        || (ctrl && (k == java.awt.event.KeyEvent.VK_C || k == java.awt.event.KeyEvent.VK_A));
                if (!skip) setError(f, false);
            }
        });
        return f;
    }

    // A colored rounded border plus some empty space inside the box.
    private static void setFieldBorder(JTextField f, Color c) {
        f.setBorder(new CompoundBorder(new RoundBorder(c, 12), new EmptyBorder(11, 15, 11, 15)));
    }

    // Removes the default Swing button look (grey background and border), so we can paint our own.
    public static void flat(JButton b) {
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
    }

    // Button makers: primary = blue, light = light blue. "IconRight" puts the arrow after the text.
    public static RoundButton primaryButtonIconRight(String text, String icon) {
        RoundButton b = new RoundButton(text, icon, PRIMARY, DARK, Color.WHITE);
        b.setHorizontalTextPosition(SwingConstants.LEFT);
        return b;
    }

    public static RoundButton lightButtonIcon(String text, String icon) {
        return new RoundButton(text, icon, LIGHT, new Color(0xCFE3EE), PRIMARY);
    }

    public static RoundButton primaryButton(String text, String icon) {
        return new RoundButton(text, icon, PRIMARY, DARK, Color.WHITE);
    }

    public static RoundButton lightButton(String text) {
        return new RoundButton(text, null, LIGHT, new Color(0xCFE3EE), PRIMARY);
    }

    // A light rounded square with an icon inside (used on the dashboard and the trip page).
    public static JComponent iconBox(String icon, int size) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = g2(g);
                g2.setColor(LIGHT);
                g2.fillRoundRect(0, 0, size, size, 28, 28);
                double s = size * 0.48;
                Icons.draw(g2, icon, (size - s) / 2, (size - s) / 2, s, PRIMARY);
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(size, size));
        return c;
    }

    // A colored message box: green when ok is true, red when it is an error.
    public static JComponent alert(String msg, boolean ok) {
        RoundPanel p = new RoundPanel(ok ? new Color(0xe8f5ec) : new Color(0xFDECEA),
                ok ? new Color(0xbfe3c9) : new Color(0xF3C2BC), 12);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(12, 16, 12, 16));
        p.add(label(msg, Font.PLAIN, 14, ok ? new Color(0x25643a) : new Color(0xA12B22)));
        return p;
    }

    // A drop-down list with our rounded look.
    public static JComboBox<String> comboBox() {
        JComboBox<String> c = new JComboBox<String>() {
            @Override
            public void paint(Graphics g) {
                Graphics2D g2 = g2(g);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.setColor(hasError(this) ? RED : isPopupVisible() || isFocusOwner() ? PRIMARY : BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2.dispose();
                super.paint(g);
            }
        };
        c.addActionListener(e -> { if (hasError(c)) setError(c, false); });
        c.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            protected JButton createArrowButton() {
                JButton b = new JButton(Icons.icon("chevron-down", 16, MUTED));
                flat(b);
                b.setBorder(new EmptyBorder(0, 10, 0, 14));
                return b;
            }
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
        });
        c.setOpaque(false);
        c.setBorder(new EmptyBorder(0, 6, 0, 0));
        c.setFont(font(Font.PLAIN, 16));
        c.setForeground(TEXT);
        c.setPreferredSize(new Dimension(320, 42));
        c.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, false);
                l.setBorder(new EmptyBorder(7, 12, 7, 12));
                l.setOpaque(index != -1);
                l.setBackground(sel ? LIGHT : Color.WHITE);
                l.setForeground(TEXT);
                return l;
            }
        });
        return c;
    }

    // Rows of "label ... value" for the confirmation page.
    // highlightLast = the last row (the total) gets a stronger color.
    public static JComponent summaryRows(String[][] rows, boolean highlightLast) {
        Column col = new Column();
        for (int i = 0; i < rows.length; i++) {
            boolean last = highlightLast && (i == rows.length - 1);
            RoundPanel p = new RoundPanel(last ? LIGHT : BG, null, 12);
            p.setLayout(new BorderLayout(16, 0));
            p.setBorder(new EmptyBorder(8, 18, 8, 18));

            JLabel name = label(rows[i][0], Font.PLAIN, 14, MUTED);
            name.setPreferredSize(new Dimension(170, 28));
            p.add(name, BorderLayout.WEST);

            String value = rows[i][1];
            if (value == null) value = "";
            p.add(label(value, Font.BOLD, last ? 17 : 15, last ? PRIMARY : DARK), BorderLayout.CENTER);
            col.put(p, 8);
        }
        return col;
    }

    // A label with smooth text. Its width is calculated from the text, so the text is never cut off.
    private static class SmoothLabel extends JLabel {
        public SmoothLabel(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = UI.g2(g);
            super.paintComponent(g2);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            String t = getText();
            if (t != null && !t.isEmpty() && !t.startsWith("<html>") && getIcon() == null) {
                Insets in = getInsets();
                int w = (int) Math.ceil(getFont().getStringBounds(t, UI.FRC).getWidth()) + in.left + in.right + 1;
                d.width = Math.max(d.width, w);
            }
            return d;
        }
    }

    // A rounded border line of a given color and radius (used by the text boxes).
    private static class RoundBorder implements Border {
        private final Color color;
        private final int radius;

        public RoundBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = UI.g2(g);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, radius * 2, radius * 2);
            g2.dispose();
        }

        public Insets getBorderInsets(Component c) { return new Insets(1, 1, 1, 1); }
        public boolean isBorderOpaque() { return false; }
    }


    // "Cancel and return to dashboard" link, shared by the booking and view pages
    public static JComponent cancelLink(Runnable action) {
        JLabel l = label("Cancel and return to dashboard", Font.PLAIN, 15, PRIMARY);
        l.setIcon(Icons.icon("arrow-left", 16, PRIMARY));
        l.setIconTextGap(8);
        l.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        l.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); }
        });
        return l;
    }
}
