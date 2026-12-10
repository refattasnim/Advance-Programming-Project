// ============================================================================
// FILE : ViewPage.java
// ROLE : The "View Booking" page: the person types a Booking ID, we search it and show the receipt
//        with a Print button.
// KEY POINTS:
//   - Search runs in the background (BookingDAO.findBooking)
//   - The page has 3 screens: search box, booking details, and a not-found / error screen
// ============================================================================
package travelagency;

// Imports: swing = components, awt = layouts and colors.
import javax.swing.*;
import java.awt.*;

// A page is simply a JPanel. MainFrame puts it into the middle of the window.
public class ViewPage extends JPanel {
    private final MainFrame frame;
    private final BookingDAO dao = new BookingDAO();
    // Which screen is shown: "view" = search box, "details" = the found booking,
    // "result" = a not-found or error message.
    private String step = "view";
    private String flashMsg;
    // The booking that was found (null if the ID does not exist).
    private Booking found;

    public ViewPage(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setOpaque(false);
        render();
    }

    // ============================================================
    // LOGIC: Search a booking by ID
    //   ID is trimmed and made UPPERCASE, then BookingDAO.findBooking() runs in the background.
    //   Not found -> 'Booking ID not found!', found -> details + voucher.
    // ============================================================
    void submit(String id) {
        // Clean the typed ID: no spaces and capital letters (bk12345 becomes BK12345).
        final String key = id.trim().toUpperCase();
        // Search in the background. Then decide which screen to show.
        Async.run(() -> found = dao.findBooking(key),
                () -> {
                    // Not found -> show a message. Found -> show the details.
                    if (found == null) {
                        flashMsg = "Booking ID not found!";
                        step = "result";
                    } else {
                        step = "details";
                    }
                    render();
                },
                message -> {
                    flashMsg = "Database error: " + message;
                    step = "result";
                    render();
                });
    }

    private void render() {
        // Rebuild the page for the current screen.
        removeAll();
        // Banner text for each screen.
        if (step.equals("details")) frame.setHeader("view", "Booking Details", "Your booking voucher");
        else if (step.equals("result")) frame.setHeader("dash", "Dashboard", "Travel Agency Booking System");
        else frame.setHeader("view", "View Booking", "Find a booking and print its details");

        frame.setPageWidth(step.equals("details") ? 1000 : 860);

        Column col = new Column();
        if (flashMsg != null) {
            col.put(UI.alert(flashMsg, false), 18);
            flashMsg = null;
        }

        // One block per screen.
        switch (step) {
            // Screen 1: the search box. The Enter key and the Next button both start the search.
            case "view": {
                Card c = new Card("View Booking by ID", "Search a booking to see and print its details");
                c.body.put(UI.label("Enter Booking ID to search:", Font.PLAIN, 20, UI.DARK), 10);
                JTextField field = UI.textField();
                c.body.put(field, 8);
                c.body.put(UI.label("Example: BK12345", Font.PLAIN, 13, UI.MUTED), 14);
                RoundButton next = UI.primaryButtonIconRight("Next", "arrow-right");
                next.addActionListener(e -> submit(field.getText()));
                field.addActionListener(e -> submit(field.getText()));
                c.body.put(UI.left(next), 0);
                col.put(c, 0);
                col.put(UI.cancelLink(frame::showDashboard), 0);
                // Put the cursor into the search box.
                SwingUtilities.invokeLater(field::requestFocusInWindow);
                break;
            }
            // Screen 2: the receipt of the found booking, with Print / Search another / Dashboard buttons.
            case "details": {
                ReceiptPanel receipt = new ReceiptPanel(found);
                col.put(receipt, 0);

                RoundButton print = UI.primaryButton("Print booking details", "printer");
                print.addActionListener(e -> VoucherPrinter.print(found, this));
                RoundButton again = UI.lightButton("Search another");
                again.addActionListener(e -> { step = "view"; render(); });
                RoundButton dash = UI.lightButton("Dashboard");
                dash.addActionListener(e -> frame.showDashboard());
                JPanel acts = UI.row(10, print, again, dash);
                acts.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
                col.put(acts, 0);
                break;
            }
            // Screen 3: only a "Back to dashboard" button (the error message is shown on top).
            default: {
                RoundButton back = UI.lightButton("Back to dashboard");
                back.addActionListener(e -> frame.showDashboard());
                col.put(UI.left(back), 0);
            }
        }

        add(col, BorderLayout.NORTH);
        revalidate();
        repaint();
        frame.scrollTop();
    }
}
