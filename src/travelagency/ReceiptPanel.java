// ============================================================================
// FILE : ReceiptPanel.java
// ROLE : The booking confirmation shown on the screen (dark header, 3 columns, small note at the bottom).
// KEY POINTS:
//   - Used after saving a booking (step 4) and on the View Booking page
//   - The payment column uses the price methods of Booking, so the numbers are always the same as the saved ones
// ============================================================================
package travelagency;

// Imports: swing = components, the border classes = lines and empty space around components, awt = layouts and colors.
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

// The booking confirmation shown on screen (header, 3 columns, footer note).
public class ReceiptPanel extends JPanel {
    // ============================================================
    // LOGIC: Receipt on screen
    //   Dark header + 3 columns: customer, trip, payment.
    // ============================================================
    public ReceiptPanel(Booking b) {
        super(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(UI.BORDER));

        // Three parts: dark header (top), 3 columns (middle), small note (bottom).
        add(buildHeader(b), BorderLayout.NORTH);
        add(buildBody(b), BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout());
        foot.setBackground(UI.BG);
        foot.setBorder(new EmptyBorder(10, 26, 10, 26));
        String note = "Booked on " + b.createdAt
                + " \u00b7 Please keep this voucher and show your Booking ID at check-in.";
        JLabel fl = UI.label(note, Font.PLAIN, 12, UI.MUTED);
        fl.setHorizontalAlignment(SwingConstants.CENTER);
        foot.add(fl);
        add(foot, BorderLayout.SOUTH);
    }

    // The dark bar: brand and "Booking Confirmation" on the left, the Booking ID on the right.
    private JComponent buildHeader(Booking b) {
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(UI.DARK);
        head.setBorder(new EmptyBorder(16, 26, 16, 26));

        Column l = new Column();
        l.put(UI.brand(26, Color.WHITE, UI.ACCENT), 0);
        JLabel conf = UI.label("Booking Confirmation", Font.PLAIN, 14, new Color(0xD6E8F2));
        conf.setFont(UI.buttonFont(14));
        l.put(conf, 0);
        head.add(l, BorderLayout.WEST);

        Column r = new Column();
        JLabel idSmall = UI.label("BOOKING ID", Font.PLAIN, 12, UI.ACCENT);
        idSmall.setHorizontalAlignment(SwingConstants.RIGHT);
        idSmall.setBorder(new EmptyBorder(0, 0, 0, 4));
        JLabel id = UI.heading(b.bookingId, 26, Color.WHITE);
        id.setHorizontalAlignment(SwingConstants.RIGHT);
        id.setBorder(new EmptyBorder(0, 0, 0, 4));
        r.put(idSmall, 0);
        r.put(id, 0);
        head.add(r, BorderLayout.EAST);
        return head;
    }

    // Three columns side by side: customer, trip details and payment.
    private JComponent buildBody(Booking b) {
        JPanel cols = new JPanel(new GridLayout(1, 3, 32, 0));
        cols.setOpaque(false);
        cols.setBorder(new EmptyBorder(16, 26, 16, 26));

        Column c1 = new Column();
        c1.put(heading("CUSTOMER"), 6);
        c1.put(field("Name", b.name), 0);
        c1.put(field("Mobile", b.mobile), 0);
        c1.put(field("Email", b.email), 0);
        c1.put(field("Address", b.address), 0);

        Column c2 = new Column();
        c2.put(heading("TRIP DETAILS"), 6);
        c2.put(field("Travel date", Validator.formatDate(b.date)), 0);
        c2.put(field("Destination", b.destination), 0);
        c2.put(field("Vehicle", b.vehicle + " (" + b.seats + " seats)"), 0);
        c2.put(field("Hotel", b.hotelName), 0);
        c2.put(field("Rooms", b.roomsText()), 0);

        Column c3 = new Column();
        c3.put(heading("PAYMENT"), 6);
        c3.put(paymentTable(b), 0);

        cols.add(atTop(c1));
        cols.add(atTop(c2));
        cols.add(atTop(c3));
        return cols;
    }

    // ============================================================
    // LOGIC: Payment breakdown
    //   Transport, discount (if any), rooms and TOTAL, taken from the Booking price methods.
    // ============================================================
    private JComponent paymentTable(Booking b) {
        Column pay = new Column();
        pay.put(payRow(b.vehicle + " x " + b.seats + " @ " + Booking.seatPrice(b.vehicle),
                b.transportCost() + " BDT", false), 0);
        // The discount row is shown only when there is a discount.
        if (b.discount() > 0) {
            pay.put(payRow("Transport discount (10%)", "- " + b.discount() + " BDT", false), 0);
        }
        // One row for every room type that was booked (quantity above 0).
        String[] types = {"Single", "Double", "Family"};
        for (int i = 0; i < types.length; i++) {
            int qty = b.roomsOf(types[i]);
            if (qty > 0) {
                pay.put(payRow(types[i] + " room x " + qty + " @ " + Booking.roomPrice(types[i]),
                        (qty * Booking.roomPrice(types[i])) + " BDT", false), 0);
            }
        }
        // The last row: the total price that was saved in the database (bold, with a thick line above).
        pay.put(payRow("Total", b.totalPrice + " BDT", true), 0);
        return pay;
    }

    // keeps a column at the top of its cell instead of stretching it
    private JComponent atTop(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(c, BorderLayout.NORTH);
        return p;
    }

    // A small blue column title (CUSTOMER, TRIP DETAILS, PAYMENT).
    private JComponent heading(String text) {
        return UI.label(text, Font.BOLD, 13, UI.PRIMARY);
    }

    // One block with a small grey label, a bold value and a line below.
    private JComponent field(String label, String value) {
        Column c = new Column();
        c.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, UI.BORDER), new EmptyBorder(7, 0, 7, 0)));
        c.put(UI.label(label, Font.PLAIN, 12, UI.MUTED), 0);
        c.put(UI.label(value, Font.BOLD, 15, UI.DARK), 0);
        return c;
    }

    // One payment row: text on the left, amount on the right. The total row is bigger and bold.
    private JComponent payRow(String left, String right, boolean total) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(new CompoundBorder(
                total ? new MatteBorder(2, 0, 0, 0, UI.DARK) : new MatteBorder(0, 0, 1, 0, UI.BORDER),
                new EmptyBorder(7, 0, 7, 0)));
        int size = total ? 19 : 14;
        int style = total ? Font.BOLD : Font.PLAIN;
        p.add(UI.label(left, style, size, total ? UI.DARK : UI.TEXT), BorderLayout.CENTER);
        JLabel rightLabel = UI.label(right, style, size, total ? UI.DARK : UI.TEXT);
        rightLabel.setBorder(new EmptyBorder(0, 6, 0, 0));
        p.add(rightLabel, BorderLayout.EAST);
        return p;
    }
}
