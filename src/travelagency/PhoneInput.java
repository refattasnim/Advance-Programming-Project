// ============================================================================
// FILE : PhoneInput.java
// ROLE : The mobile number box for Bangladesh: a fixed "+880" label and a text box.
// KEY POINTS:
//   - Every key press cleans the text with Validator.cleanMobile()
//   - A space is put after the 4th digit (1712 345678)
// ============================================================================
package travelagency;

// Imports: swing = panel and text box, KeyAdapter / KeyEvent = react after each key press.
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

// Mobile number box for Bangladesh: fixed "+880" label + a text field.
// Pasting "+8801712345678" or "01712345678" both become "1712 345678".
public class PhoneInput extends JPanel {
    // The text box where the digits are typed.
    private final JTextField field = UI.textField();

    public PhoneInput(String startDigits) {
        // BorderLayout(10, 0) = left / right areas with 10 pixels between them.
        super(new BorderLayout(10, 0));
        setOpaque(false);
        // WEST = the fixed "+880" label, CENTER = the text box.
        add(UI.label("+880", Font.BOLD, 17, UI.DARK), BorderLayout.WEST);
        add(field, BorderLayout.CENTER);

        // After every key press (keyReleased), clean and format the text.
        field.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { format(); }
        });
        // Show the digits typed earlier (when the person returns to this page), formatted.
        field.setText(startDigits);
        format();
    }

    // keep only digits, drop a leading 880 or 0, put a space after 4 digits
    // ============================================================
    // LOGIC: Mobile box auto-format
    //   After every key press: Validator.cleanMobile() keeps only digits, then a space is put after 4 digits (1712 345678).
    // ============================================================
    private void format() {
        // Clean the text, then put one space after the 4th digit.
        String digits = Validator.cleanMobile(field.getText());
        String shown = digits.length() > 4 ? digits.substring(0, 4) + " " + digits.substring(4) : digits;
        // Change the box only when the text really differs (avoids useless updates).
        if (!shown.equals(field.getText())) field.setText(shown);
    }

    // Enter pressed in the mobile box
    public void addActionListener(java.awt.event.ActionListener l) {
        field.addActionListener(l);
    }

    // the text box inside (for the cursor and the red border)
    public JTextField getField() {
        return field;
    }

    // The digits without the space, e.g. "1712345678". The validation uses this.
    public String getDigits() {
        return field.getText().replace(" ", "");
    }
}
