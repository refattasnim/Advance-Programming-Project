// ============================================================================
// FILE : DashboardPage.java
// ROLE : The home page: 3 number boxes (destinations, hotels, bookings) and 3 big buttons
//        (Book Travel, View Booking, Exit).
// KEY POINTS:
//   - The numbers come from BookingDAO.getCounts() and are loaded in the background
//   - The page appears at once and the numbers fill in when the database answers
// ============================================================================
package travelagency;

// Imports: swing = components, EmptyBorder = empty space around a component, awt = layouts and colors.
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// A page is simply a JPanel. MainFrame puts it into the middle of the window.
public class DashboardPage extends JPanel {
    // The 3 numbers from the database (filled by the background job).
    private int[] counts;
    // Short constructor: there is no message to show.
    public DashboardPage(MainFrame frame) { this(frame, null); }

    // ============================================================
    // LOGIC: Dashboard numbers
    //   The 3 numbers (destinations, hotels, bookings) come from BookingDAO.getCounts() in the background (Async).
    // ============================================================
    public DashboardPage(MainFrame frame, String flashMsg) {
        setLayout(new BorderLayout());
        setOpaque(false);
        // Tell the main window what to write in its blue banner and which menu button is active.
        frame.setHeader("dash", "Dashboard", "Plan your trip: transport, hotels and rooms in one place");

        // Column = a vertical stack of components.
        Column col = new Column();
        // A message from another page (for example an error) is shown at the top.
        if (flashMsg != null) col.put(UI.alert(flashMsg, false), 18);

        // An empty place for a database error. It is filled only if loading the numbers fails.
        JPanel errorBox = new JPanel(new BorderLayout());
        errorBox.setOpaque(false);
        col.put(errorBox, 0);

        // The 3 numbers start as "-" and are replaced when the database answers.
        JLabel[] numbers = {
                UI.heading("-", 26, UI.PRIMARY), UI.heading("-", 26, UI.PRIMARY), UI.heading("-", 26, UI.PRIMARY)};
        // GridLayout(1, 3) = 1 row with 3 equal columns, 14 pixels between them.
        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("pin", numbers[0], "Destinations"));
        stats.add(statCard("brief", numbers[1], "Partner hotels"));
        stats.add(statCard("check", numbers[2], "Bookings made"));
        col.put(stats, 14);

        // The menu card with the 3 big buttons.
        Card menu = new Card("What would you like to do?", "Choose an option to continue");
        JPanel tiles = new JPanel(new GridLayout(1, 3, 14, 0));
        tiles.setOpaque(false);
        TileButton t1 = new TileButton("plane", "Book Travel", "Transport, hotel & rooms");
        TileButton t2 = new TileButton("search", "View Booking", "Search by ID & print voucher");
        TileButton t3 = new TileButton("exit", "Exit", "End this session");
        // What each button does: open the booking page, open the view page, or say goodbye.
        t1.addActionListener(e -> frame.showBook());
        t2.addActionListener(e -> frame.showView());
        t3.addActionListener(e -> frame.showBye());
        tiles.add(t1);
        tiles.add(t2);
        tiles.add(t3);
        menu.body.put(tiles, 0);
        col.put(menu, 0);
        add(col, BorderLayout.NORTH);

        // Ask the database for the 3 numbers in the background, so the page appears at once.
        BookingDAO dao = new BookingDAO();
        Async.run(() -> counts = dao.getCounts(),
                () -> {
                    // Success: write the real numbers into the boxes.
                    for (int i = 0; i < 3; i++) numbers[i].setText(String.valueOf(counts[i]));
                },
                // Failure: show the error message in the empty error place.
                message -> {
                    JPanel box = new JPanel(new BorderLayout());
                    box.setOpaque(false);
                    box.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
                    box.add(UI.alert("Database error: " + message, false));
                    errorBox.add(box);
                    errorBox.revalidate();
                    errorBox.repaint();
                });
    }

    // Builds one number box: icon on the left, the number and its caption on the right.
    private JComponent statCard(String icon, JLabel number, String text) {
        RoundPanel p = new RoundPanel(Color.WHITE, UI.BORDER, 16);
        p.setLayout(new BorderLayout(14, 0));
        p.setBorder(new EmptyBorder(12, 14, 12, 14));
        p.add(UI.iconBox(icon, 42), BorderLayout.WEST);
        Column c = new Column();
        c.put(number, 0);
        c.put(UI.label(text, Font.PLAIN, 14, UI.MUTED), 0);
        JPanel mid = new JPanel(new GridBagLayout());
        mid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        mid.add(c, g);
        p.add(mid, BorderLayout.CENTER);
        return p;
    }
}
