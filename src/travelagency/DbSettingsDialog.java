// ============================================================================
// FILE : DbSettingsDialog.java
// ROLE : The "Database Settings" window: the user can type host, port, database, user and password
//        when the database cannot be reached, without changing any code.
// KEY POINTS:
//   - "Test connection" tries to connect with the typed values
//   - OK saves the settings only if they really work
// ============================================================================
package travelagency;

// Imports: swing = input boxes and the dialog, awt = layout classes.
import javax.swing.*;
import java.awt.*;

// A helper class with one static method, show(). It returns true when working settings were saved.
public class DbSettingsDialog {
    // ============================================================
    // LOGIC: Database Settings window
    //   Host, port, database, user, password. 'Test connection' uses DBConnection.test(),
    //   OK saves to ~/.travelJ/db.properties.
    // ============================================================
    public static boolean show(Component parent, String problem) {
        // Input boxes, filled with the current settings. (22 / 6 = width of the box in characters.)
        JTextField host = new JTextField(DBConnection.get("db.host"), 22);
        JTextField port = new JTextField(DBConnection.get("db.port"), 6);
        JTextField name = new JTextField(DBConnection.get("db.name"), 22);
        JTextField user = new JTextField(DBConnection.get("db.user"), 22);
        JPasswordField pass = new JPasswordField(DBConnection.get("db.pass"), 22);
        // SSL option: REQUIRED for the online database, PREFERRED for a local XAMPP database.
        JComboBox<String> ssl = new JComboBox<>(new String[]{"PREFERRED", "REQUIRED", "DISABLED"});
        ssl.setSelectedItem(DBConnection.get("db.ssl"));
        JLabel status = new JLabel(" ");

        // "Test connection" button: tries to connect with the typed values and shows the result
        // in the status label (green = connected, red = error).
        JButton test = new JButton("Test connection");
        test.addActionListener(e -> {
            try {
                DBConnection.test(host.getText().trim(), port.getText().trim(), name.getText().trim(),
                        user.getText().trim(), new String(pass.getPassword()), (String) ssl.getSelectedItem());
                status.setForeground(new Color(0x15803d));
                status.setText("Connected OK");
            } catch (Exception ex) {
                status.setForeground(new Color(0xb91c1c));
                String m = String.valueOf(ex.getMessage());
                status.setText("<html>" + (m.length() > 140 ? m.substring(0, 140) + "..." : m) + "</html>");
            }
        });

        // Build the form: label on the left, box on the right, one row per setting.
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        // If the window was opened because of an error, show that error in red at the top.
        if (problem != null) {
            JLabel l = new JLabel("<html><b>Could not connect to the database.</b><br>" + problem + "</html>");
            l.setForeground(new Color(0xb91c1c));
            p.add(l, c);
            c.gridy++;
        }
        c.gridwidth = 1;
        String[] labels = {"Host", "Port", "Database", "User", "Password", "SSL"};
        Component[] fields = {host, port, name, user, pass, ssl};
        for (int i = 0; i < labels.length; i++) {
            c.gridx = 0; p.add(new JLabel(labels[i]), c);
            c.gridx = 1; p.add(fields[i], c);
            c.gridy++;
        }
        c.gridx = 0; p.add(test, c);
        c.gridx = 1; p.add(status, c);

        // Show the window again and again until the settings work or the user presses Cancel.
        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, p, "Database Settings",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            // Cancel -> return false (the caller decides what to do, for example close the program).
            if (r != JOptionPane.OK_OPTION) return false;
            try {
                String pw = new String(pass.getPassword());
                // Test the settings first. Only working settings are saved.
                DBConnection.test(host.getText().trim(), port.getText().trim(), name.getText().trim(),
                        user.getText().trim(), pw, (String) ssl.getSelectedItem());
                // Working settings -> save them to the user's file and return true.
                DBConnection.save(host.getText().trim(), port.getText().trim(), name.getText().trim(),
                        user.getText().trim(), pw, (String) ssl.getSelectedItem());
                return true;
            } catch (Exception ex) {
                status.setForeground(new Color(0xb91c1c));
                // Not saved: the loop shows the window again, so the values can be corrected.
                status.setText("Not saved - connection failed. Check the values.");
            }
        }
    }
}
