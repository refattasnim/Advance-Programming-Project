// ============================================================================
// FILE : BookingWizard.java
// ROLE : The "Book Travel" page. It does not hold the forms itself, it only decides WHICH step is shown
//        and builds step 3 (confirmation) and step 4 (receipt).
// KEY POINTS:
//   - Step 1 = CustomerStep, Step 2 = TripStep, Step 3 = confirm here, Step 4 = receipt here
//   - All the data is collected in ONE Booking object (b) while the person moves through the steps
//   - Confirm -> BookingDAO.saveBooking() runs in the background (Async)
// ============================================================================
package travelagency;

// Imports: swing = components, awt = layout and fonts, java.time = the booking time (Bangladesh time),
// Locale = makes sure the month / AM-PM text is in English.
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

// ----------------------------------------------------------------------------
// The "Book Travel" page. It only decides WHICH step is shown:
//   1 CustomerStep   2 TripStep   3 confirmation (below)   4 done / receipt (below)
// All the data lives in the Booking object "b".
public class BookingWizard extends JPanel {
    // frame = the main window (used to change the banner and step bar, or to go to another page).
    private final MainFrame frame;
    // dao = our only way to talk to the database.
    private final BookingDAO dao = new BookingDAO();

    private Booking b = new Booking();     // the booking being filled in
    private Booking saved;                 // the same booking after it was saved
    // The current step: 1 = customer, 2 = trip, 3 = confirm, 4 = receipt.
    private int step = 1;
    private boolean fromSummary = false;   // true when "Edit" was pressed on the confirmation page
    private String flashMsg;               // message shown once on top of the next page
    // Error text if the hotels could not be loaded from the database.
    private String loadError;
    private String errorBox;               // which box was wrong (the next page puts the cursor there); null = none

    // Constructor: remember the main window and draw the first step.
    public BookingWizard(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setOpaque(false);
        render();
    }

    // ============================================================
    // LOGIC: Which step is shown
    //   step 1 = customer, 2 = trip, 3 = confirm, 4 = receipt. render() rebuilds the page for the current step.
    // ============================================================
    private void render() {
        // Throw away the old page, then build the page of the current step.
        removeAll();

        // Banner text and step bar. The receipt page (step 4) has no step bar.
        if (step == 4) {
            frame.setHeader("dash", "Booking Complete", "Your booking is confirmed");
        } else {
            frame.setHeader("book", "Book Travel", "Complete your booking in 3 simple steps");
            frame.setStepper(new Stepper(step - 1));
        }
        // The receipt page is wider (1000 pixels) than the form pages (860).
        frame.setPageWidth(step == 4 ? 1000 : 860);
        frame.setTopAligned(true);

        // Column = a vertical stack of components. col.put(component, gap) adds one below the previous.
        Column col = new Column();
        // A waiting message (usually an error) is shown once at the top, then forgotten.
        if (flashMsg != null) {
            col.put(UI.alert(flashMsg, false), 18);
            flashMsg = null;
        }

        // Choose the page of the current step.
        if (step == 1) {
            String boxToFocus = errorBox;  // used once, by the step that is built now
            errorBox = null;
            col.put(new CustomerStep(b, this::fail, this::customerDone, boxToFocus), 0);
        }
        else if (step == 2) col.put(buildTripStep(), 0);   // takes errorBox when the trip step is really built
        else {
            errorBox = null;
            col.put(step == 3 ? buildConfirmStep() : buildDoneStep(), 0);
        }

        // Steps 1 to 3 get a "Cancel and return to dashboard" link.
        if (step <= 3) col.put(UI.cancelLink(frame::showDashboard), 0);

        // Put the new page into this panel and repaint the window.
        add(col, BorderLayout.NORTH);
        revalidate();
        repaint();
        frame.scrollTop();
    }

    // ============================================================
    // LOGIC: Showing an error and pointing at the wrong box
    //   "box" says which box is wrong (name, mobile, email, address, date, destination, vehicle:Bus, seats,
    //   hotel, room:Single ...). The page is rebuilt with the message on top; the wrong box gets a red
    //   border and the cursor.
    // ============================================================
    // Show an error message without pointing at a box.
    private void fail(String msg) {
        fail(msg, null);
    }

    private void fail(String msg, String box) {
        flashMsg = msg;
        errorBox = box;
        render();
    }

    // ============================================================
    // LOGIC: Moving between steps
    //   Step 1 done -> Step 2 (or back to Step 3 if the person pressed Edit on the confirm page).
    //   Step 2 done -> Step 3.
    // ============================================================
    private void customerDone() {
        // If the person came here with "Edit" from the confirmation page, go straight back to step 3.
        step = fromSummary ? 3 : 2;
        fromSummary = false;
        render();
    }

    private void tripDone() {
        step = 3;
        render();
    }

    // ---- step 2: the hotels are loaded once; until then a "loading" card is shown ----

    // Shown while the hotels are loaded from the database (only the first time),
    // or an error with a "Try again" button if loading failed.
    private JComponent loadingCard() {
        Card c = new Card("Trip details", null);
        if (loadError != null) {
            c.body.put(UI.alert("Database error: " + loadError, false), 14);
            RoundButton retry = UI.primaryButton("Try again", null);
            retry.addActionListener(e -> { loadError = null; render(); });
            c.body.put(UI.left(retry), 0);
        } else {
            c.body.put(UI.label("Loading destinations and hotels...", Font.PLAIN, 15, UI.MUTED), 0);
            // Load in the background. When finished, draw the page again (only if the person is still on step 2).
            Async.run(() -> dao.getDestinations(),
                    () -> { if (step == 2) render(); },
                    message -> { loadError = message; if (step == 2) render(); });
        }
        return c;
    }

    private JComponent buildTripStep() {
        // Hotels are not in memory yet -> show the loading card first.
        if (!BookingDAO.isCached()) return loadingCard();
        List<String> dests;
        try {
            dests = dao.getDestinations();
        } catch (SQLException e) {
            return loadingCard();
        }
        String boxToFocus = errorBox;
        errorBox = null;
        // Create the step 2 page. The last arguments are the "what to do" actions: show an error, go back, go to the next step.
        return new TripStep(b, dao, dests, this::fail, () -> { step = 1; render(); }, this::tripDone, boxToFocus);
    }

    // ---- step 3: confirmation ----

    // ============================================================
    // LOGIC: Step 3: confirmation page
    //   Shows everything the person entered, with Edit buttons that go back to step 1 or 2.
    // ============================================================
    private JComponent buildConfirmStep() {
        Column col = new Column();
        // Tell the customer about the discount, if there is one.
        if (b.discount() > 0) col.put(UI.alert("You got a 10% discount on transport!", true), 18);

        // Card = a white rounded box with a title. We add the content into c.body.
        Card c = new Card("Confirmation", "Please check your booking. Press Edit to change something.");

        // Edit button: go back to step 1. fromSummary = true makes Next return straight here.
        JButton editCustomer = UI.lightButton("Edit");
        editCustomer.addActionListener(e -> { fromSummary = true; step = 1; render(); });
        c.body.put(sectionHeading("Customer details", editCustomer), 8);
        // summaryRows = grey rows of "label ... value". Each pair {label, value} is one row.
        c.body.put(UI.summaryRows(new String[][]{
                {"Name", b.name},
                {"Mobile", b.mobile},
                {"Email", b.email},
                {"Address", b.address}}, false), 14);

        // Edit button: go back to step 2.
        JButton editTrip = UI.lightButton("Edit");
        editTrip.addActionListener(e -> { step = 2; render(); });
        c.body.put(sectionHeading("Trip details", editTrip), 8);
        c.body.put(UI.summaryRows(new String[][]{
                {"Travel date", Validator.formatDate(b.date)},
                {"Destination", b.destination},
                {"Vehicle", b.vehicle},
                {"Seats", String.valueOf(b.seats)},
                {"Hotel", b.hotelName},
                {"Rooms", b.roomsText()}}, false), 14);

        // Price summary. The transport cost shown here already has the discount taken off.
        c.body.put(sectionHeading("Price", null), 8);
        c.body.put(UI.summaryRows(new String[][]{
                {"Transport cost", (b.transportCost() - b.discount()) + " BDT"},
                {"Room cost", b.roomCost() + " BDT"},
                {"Total price", b.calculateTotal() + " BDT"}}, true), 14);

        // The Confirm button saves the booking (see confirmBooking).
        RoundButton confirm = UI.primaryButton("Confirm booking", "check");
        confirm.addActionListener(e -> confirmBooking(confirm));
        c.body.put(UI.left(confirm), 0);

        col.put(c, 0);
        return col;
    }

    // A small heading row: the title on the left and an optional Edit button on the right.
    private JComponent sectionHeading(String text, JButton editButton) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(UI.heading(text, 16, UI.DARK), BorderLayout.WEST);
        if (editButton != null) p.add(editButton, BorderLayout.EAST);
        return p;
    }

    // ============================================================
    // LOGIC: Confirm button -> save to database
    //   Calls BookingDAO.saveBooking() in the background (Async).
    //   Success -> Step 4 (receipt). Failure (e.g. seats just taken) -> back to Step 2 with the message.
    // ============================================================
    private void confirmBooking(RoundButton button) {
        // Disable the button, so a double click cannot save the booking twice.
        button.setEnabled(false);
        button.setText("Saving...");
        // Keep a reference to the booking that is being saved.
        final Booking toSave = b;
        // Calculate the final price right before saving.
        toSave.totalPrice = toSave.calculateTotal();
        // Save in the background. saveBooking() returns the new Booking ID.
        Async.run(() -> toSave.bookingId = dao.saveBooking(toSave),
                () -> {
                    // Success: remember the time (Bangladesh time), show the receipt (step 4)
                    // and start a fresh empty Booking for the next customer.
                    toSave.createdAt = LocalDateTime.now(ZoneId.of("Asia/Dhaka"))
                            .format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a", Locale.ENGLISH));
                    saved = toSave;
                    b = new Booking();
                    step = 4;
                    render();
                },
                // Failure (for example the seats were just taken): go back to step 2 and show the message.
                message -> {
                    flashMsg = message;
                    step = 2;
                    render();
                });
    }

    // ============================================================
    // LOGIC: Step 4: receipt + print voucher
    //   Shows the Booking ID, the receipt (ReceiptPanel) and the Print Voucher button (VoucherPrinter).
    // ============================================================
    private JComponent buildDoneStep() {
        Column col = new Column();
        // Green message with the new Booking ID.
        col.put(UI.alert("<html>Travel booked successfully! Your Booking ID is&nbsp; <b>" + saved.bookingId + "</b></html>", true), 18);
        // The receipt with all booking details.
        col.put(new ReceiptPanel(saved), 0);

        // Print button (uses VoucherPrinter) and Back-to-dashboard button.
        RoundButton print = UI.primaryButton("Print booking details", "printer");
        print.addActionListener(e -> VoucherPrinter.print(saved, this));
        RoundButton home = UI.lightButton("Back to dashboard");
        home.addActionListener(e -> frame.showDashboard());
        JPanel buttons = UI.row(10, print, home);
        buttons.setBorder(BorderFactory.createEmptyBorder(15, 0, 19, 0));
        col.put(buttons, 0);
        return col;
    }
}
