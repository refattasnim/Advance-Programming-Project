// ============================================================================
// FILE : VoucherPrinter.java
// ROLE : Prints the booking voucher on one A4 page. The page is drawn line by line with drawString().
// KEY POINTS:
//   - print() opens the print dialog and gives Java a Printable (a method that draws one page)
//   - draw() writes the voucher from top to bottom; y grows after every line
// ============================================================================
package travelagency;

// Imports: javax.print = print settings (paper size), java.awt.print = the printing system itself,
// java.awt = drawing (Graphics2D, fonts, colors).
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.MediaSizeName;
import javax.swing.*;
import java.awt.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

// Prints a simple A4 booking voucher: a title, then "Label ........ Value" lines.
public class VoucherPrinter {

    // ============================================================
    // LOGIC: Print voucher
    //   Opens the Windows print dialog and gives Java a Printable = a method that draws one A4 page.
    // ============================================================
    public static void print(Booking b, Component parent) {
        // PrinterJob = Java's printing system.
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Booking " + b.bookingId);

        // Ask for A4 paper.
        PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
        attrs.add(MediaSizeName.ISO_A4);

        // Printable = "draw page number 'page' on this Graphics"
        job.setPrintable((Graphics g, PageFormat pf, int page) -> {
            if (page > 0) return Printable.NO_SUCH_PAGE;      // only one page
            Graphics2D g2 = (Graphics2D) g;
            // Move the pen inside the printable area (the page margins).
            g2.translate(pf.getImageableX(), pf.getImageableY());
            // Draw the voucher text on the page.
            draw(g2, b, (int) pf.getImageableWidth());
            return Printable.PAGE_EXISTS;
        });

        // Show the print dialog. Print only if the user pressed OK.
        if (job.printDialog(attrs)) {
            try {
                job.print(attrs);
            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(parent, "Could not print: " + e.getMessage());
            }
        }
    }

    // ---- drawing: y goes down the page, every line adds to y ----

    // ============================================================
    // LOGIC: Drawing the voucher on A4
    //   Writes the voucher top to bottom. Every text() call draws one line with drawString()
    //   and returns the next y position.
    // ============================================================
    private static void draw(Graphics2D g, Booking b, int width) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int y = 30;

        // y = the vertical position. It grows after every line, so each line is drawn below the previous one.
        y = text(g, "Travel Agency", Font.BOLD, 24, UI.PRIMARY, 0, y) + 6;
        y = text(g, "Booking Voucher", Font.PLAIN, 14, Color.GRAY, 0, y) + 14;
        y = text(g, "Booking ID: " + b.bookingId, Font.BOLD, 20, Color.BLACK, 0, y) + 6;
        y = line(g, width, y) + 22;

        // Block 1: customer details.
        y = section(g, "CUSTOMER", y);
        y = row(g, "Name", b.name, width, y);
        y = row(g, "Mobile", b.mobile, width, y);
        y = row(g, "Email", b.email, width, y);
        y = row(g, "Address", b.address, width, y) + 18;

        // Block 2: trip details.
        y = section(g, "TRIP", y);
        y = row(g, "Travel date", Validator.formatDate(b.date), width, y);
        y = row(g, "Destination", b.destination, width, y);
        y = row(g, "Vehicle", b.vehicle + " (" + b.seats + " seats)", width, y);
        y = row(g, "Hotel", b.hotelName, width, y);
        y = row(g, "Rooms", b.roomsText(), width, y) + 18;

        // Block 3: payment (the discount line appears only when there is a discount).
        y = section(g, "PAYMENT", y);
        y = row(g, "Transport", b.transportCost() + " BDT", width, y);
        if (b.discount() > 0) y = row(g, "Discount (10%)", "- " + b.discount() + " BDT", width, y);
        y = row(g, "Rooms", b.roomCost() + " BDT", width, y);
        y = line(g, width, y + 4) + 20;
        y = row(g, "TOTAL", b.totalPrice + " BDT", width, y) + 26;

        // The last line: a small grey note.
        text(g, "Booked on " + b.createdAt + ". Please show your Booking ID at check-in.",
                Font.PLAIN, 11, Color.GRAY, 0, y);
    }

    // draws one line of text, returns the y of the next line
    private static int text(Graphics2D g, String s, int style, int size, Color color, int x, int y) {
        g.setFont(UI.font(style, size));
        g.setColor(color);
        g.drawString(s, x, y);
        return y + size + 6;
    }

    // A small blue block title (CUSTOMER / TRIP / PAYMENT).
    private static int section(Graphics2D g, String title, int y) {
        return text(g, title, Font.BOLD, 13, UI.PRIMARY, 0, y) + 4;
    }

    // "Label" on the left, value starting at x = 130
    private static int row(Graphics2D g, String label, String value, int width, int y) {
        text(g, label, Font.PLAIN, 13, Color.GRAY, 0, y);
        g.setFont(UI.font(Font.BOLD, 13));
        g.setColor(Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        int x = 130;
        // break a long value (like an address) into several lines
        StringBuilder current = new StringBuilder();
        // Add the text word by word. When a line would become too wide, draw it and continue on a new line below.
        for (String word : value.split(" ")) {
            if (current.length() > 0 && fm.stringWidth(current + " " + word) > width - x) {
                g.drawString(current.toString(), x, y);
                y += 19;
                current.setLength(0);
            }
            current.append(current.length() == 0 ? "" : " ").append(word);
        }
        g.drawString(current.toString(), x, y);
        return y + 21;
    }

    // Draws a thin grey horizontal line.
    private static int line(Graphics2D g, int width, int y) {
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(0, y, width, y);
        return y;
    }
}
