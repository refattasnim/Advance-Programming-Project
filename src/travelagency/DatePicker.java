// ============================================================================
// FILE : DatePicker.java
// ROLE : The travel date box: a JSpinner (a box with up / down arrows) that shows dd-MM-yyyy.
// KEY POINTS:
//   - Minimum = today, maximum = today + 2 years, so past dates cannot be chosen
//   - The arrows change the date one day at a time
// ============================================================================
package travelagency;

// Imports: swing = the spinner, BasicSpinnerUI = lets us draw our own arrow buttons,
// Calendar / Date = the old date classes the spinner needs, LocalDate = the modern date class we use.
import javax.swing.*;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.function.Consumer;

// A date box (JSpinner) painted like the destination box: rounded border, small arrows.
// Days before "min" or after "max" cannot be chosen.
public class DatePicker extends JSpinner {

    // ============================================================
    // LOGIC: Date picker (past dates not allowed)
    //   A JSpinner with a date model: minimum = today, maximum = today + 2 years (given by TripStep),
    //   so the person cannot choose a past day. The arrows change the day.
    // ============================================================
    public DatePicker(LocalDate initial, LocalDate min, LocalDate max) {
        // SpinnerDateModel(start, earliest, latest, step): the arrows move one DAY at a time,
        // and the person cannot go before "min" or after "max".
        super(new SpinnerDateModel(toDate(initial), toDate(min), toDate(max), Calendar.DAY_OF_MONTH));

        // the two arrow buttons: flat, with our own icons
        setUI(new BasicSpinnerUI() {
            protected Component createNextButton() {
                JButton b = arrow(true);
                installNextButtonListeners(b);
                return b;
            }
            protected Component createPreviousButton() {
                JButton b = arrow(false);
                installPreviousButtonListeners(b);
                return b;
            }
        });

        // The text part of the spinner shows the date as dd-MM-yyyy (for example 05-12-2026).
        JSpinner.DateEditor editor = new JSpinner.DateEditor(this, "dd-MM-yyyy");
        setEditor(editor);
        editor.setOpaque(false);
        // Style the text box inside the spinner (transparent, our font and color).
        JTextField text = editor.getTextField();
        text.setOpaque(false);
        text.setFont(UI.font(Font.PLAIN, 16));
        text.setForeground(UI.TEXT);
        text.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));
        text.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { repaint(); }
            public void focusLost(FocusEvent e)   { repaint(); }
        });

        // red marker goes away when the date is changed (arrows or typing)
        addChangeListener(e -> { if (UI.hasError(this)) UI.setError(this, false); });
        text.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void typed() { if (UI.hasError(DatePicker.this)) UI.setError(DatePicker.this, false); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { typed(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { typed(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { }
        });

        // Final look of the whole date box: no own background, some space on the left, fixed size 220 x 42.
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        setPreferredSize(new Dimension(220, 42));
    }

    // the text box inside (the cursor goes here)
    public JComponent getFocusTarget() {
        return ((JSpinner.DefaultEditor) getEditor()).getTextField();
    }

    public LocalDate getDate() {
        // The spinner holds an old-style java.util.Date. Convert it to a modern LocalDate (a date without time).
        Date d = (Date) getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    // Call "action" every time the person picks another date.
    public void onChange(Consumer<LocalDate> action) {
        addChangeListener(e -> action.accept(getDate()));
    }

    // white rounded box + border (blue while typing), same look as UI.comboBox()
    @Override
    public void paint(Graphics g) {
        // g2 = our "pen". The white rounded box and its border are drawn by hand.
        Graphics2D g2 = UI.g2(g);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        // Border color: red = wrong, blue = the cursor is inside, grey = normal.
        boolean focus = ((JSpinner.DefaultEditor) getEditor()).getTextField().isFocusOwner();
        g2.setColor(UI.hasError(this) ? UI.RED : focus ? UI.PRIMARY : UI.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
        g2.dispose();
        // Let Swing draw the text and the arrows on top of our box.
        super.paint(g);
    }

    // Builds one small up / down arrow button.
    private static JButton arrow(boolean up) {
        JButton b = new JButton(new ArrowIcon(up));
        UI.flat(b);
        b.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 14));
        b.setPreferredSize(new Dimension(40, 20));
        return b;
    }

    // small chevron pointing up or down
    private static class ArrowIcon implements Icon {
        private final boolean up;
        ArrowIcon(boolean up) { this.up = up; }
        public int getIconWidth()  { return 12; }
        public int getIconHeight() { return 8; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = UI.g2(g);
            g2.setColor(UI.MUTED);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (up) {
                g2.drawLine(x + 1, y + 6, x + 6, y + 1);
                g2.drawLine(x + 6, y + 1, x + 11, y + 6);
            } else {
                g2.drawLine(x + 1, y + 1, x + 6, y + 6);
                g2.drawLine(x + 6, y + 6, x + 11, y + 1);
            }
            g2.dispose();
        }
    }

    // LocalDate -> java.util.Date (the spinner model needs the old Date type).
    private static Date toDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
