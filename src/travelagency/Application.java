// ============================================================================
// FILE : Application.java
// ROLE : Entry point of the whole program. Java starts here (the main method).
//        It shows a splash window, tests the database and then opens the main window.
// KEY POINTS:
//   - Database work runs in the background (Async), so the splash never freezes
//   - If the database cannot be reached, the Database Settings window opens
// ============================================================================
package travelagency;

// Imports: javax.swing = window and button classes, java.awt = colors, fonts and layouts,
// java.sql.Statement = used to run one simple SQL command.
import javax.swing.*;
import java.awt.*;
import java.sql.Statement;

// Application only holds main(). It has no data of its own, so everything here is static.
public class Application {
    // ============================================================
    // LOGIC: Program start
    //   Shows a splash, connects to the database, then opens MainFrame.
    //   If the database cannot be reached, the Database Settings window opens.
    // ============================================================
    public static void main(String[] args) {
        // Ask Java to draw smooth (anti-aliased) text, so the fonts look sharp on screen.
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Use the same "cross-platform" look on every computer, so the program looks the same everywhere.
        // If this fails we ignore the error and keep the default look.
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) { }

        // Swing windows must be created on the "screen thread" (Event Dispatch Thread).
        // invokeLater() puts our code on that thread.
        SwingUtilities.invokeLater(() -> {
            // STEP 1: show the splash window (a small window without a title bar).
            JWindow splash = splash();
            splash.setVisible(true);

            // STEP 2: test the database in the BACKGROUND, so the splash does not freeze.
            // Async.run(job, whenDone, whenError): job = the work, whenDone = success, whenError = failure.
            // STEP 3 (the last two arguments below): success -> start(splash, null) opens the main window;
            //   failure -> start(splash, message) gets the error text.
            Async.run(() -> {
                // Run one tiny query only to prove that the connection works.
                try (Statement st = DBConnection.getConnection().createStatement()) {
                    st.execute("SELECT 1 FROM hotels LIMIT 1");
                }
                // Also load the hotels into memory now (hotel cache), so the Book Travel page opens fast later.
                new BookingDAO().getDestinations();
            }, () -> start(splash, null), message -> start(splash, message));
        });
    }

    // Called after the database test. error == null means the database is fine.
    private static void start(JWindow splash, String error) {
        // Close the splash window first.
        splash.dispose();

        // Database problem: let the user fix the settings. If they press Cancel, the program exits.
        if (error != null) {
            if (!DbSettingsDialog.show(null, error)) System.exit(0);
            // Settings were saved: load the hotels again in the background.
            // (The empty { } blocks mean "do nothing" when it is done or when it fails.)
            Async.run(() -> new BookingDAO().getDestinations(), () -> { }, message -> { });
        }
        // Open the main window of the program.
        new MainFrame().setVisible(true);
    }

    // Builds the splash window: dark background, the brand name and a "Connecting..." text.
    private static JWindow splash() {
        JWindow w = new JWindow();
        // A panel is a container. BorderLayout has 5 areas (NORTH, SOUTH, EAST, WEST, CENTER).
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UI.DARK);
        p.setBorder(BorderFactory.createEmptyBorder(26, 44, 26, 44));
        p.add(UI.brand(28, Color.WHITE, UI.ACCENT), BorderLayout.CENTER);
        JLabel l = UI.label("Connecting to the database...", Font.PLAIN, 14, new Color(0xBBD3E0));
        l.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        p.add(l, BorderLayout.SOUTH);
        w.setContentPane(p);
        // pack() = make the window just big enough for its content, then centre it on the screen.
        w.pack();
        w.setLocationRelativeTo(null);
        return w;
    }
}