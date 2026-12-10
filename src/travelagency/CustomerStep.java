// ============================================================================
// FILE : CustomerStep.java
// ROLE : Step 1 of the booking: name, mobile number, email and address.
//        It writes the values into the Booking object and goes to step 2 only when everything is valid.
// KEY POINTS:
//   - Mobile: PhoneInput + Validator (Bangladesh number rules)
//   - Email: only small letters / digits / @ / . can be typed, and it must end with @gmail.com
//   - A wrong box gets a red border and the cursor (UI.markAndFocusLater)
// ============================================================================
package travelagency;

// Imports: swing = text boxes and labels, KeyAdapter / KeyEvent = react to typed keys,
// BiConsumer = an action that takes two values (error message, wrong box).
import javax.swing.*;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.BiConsumer;

// ----------------------------------------------------------------------------
// Step 1 of the booking: name, mobile, email, address.
// It fills the Booking "b" and calls onNext when everything is valid.
public class CustomerStep extends Card {
    // b = the booking being filled. This step writes the customer details into it.
    private final Booking b;
    private final BiConsumer<String, String> onFail;   // shows an error message on the page (message, wrong box)
    private final Runnable onNext;           // goes to the next step

    // The input boxes of this page.
    private final JTextField nameField = UI.textField();
    private final JTextField emailField = UI.textField();
    private final JTextField addressField = UI.textField();
    private final PhoneInput phoneInput;

    public CustomerStep(Booking b, BiConsumer<String, String> onFail, Runnable onNext, String errorBox) {
        // Card title and subtitle (the Card parent class builds the white box).
        super("Customer details", "Please enter the traveller's information");
        this.b = b;
        this.onFail = onFail;
        this.onNext = onNext;

        // b.mobile is saved as 01712345678 - the box wants only 1712345678
        String digits = (b.mobile != null && b.mobile.startsWith("0")) ? b.mobile.substring(1) : "";
        phoneInput = new PhoneInput(digits);
        // If the person comes back with Back / Edit, the old values are put into the boxes again.
        // (nz = "null becomes empty text", so the box never shows the word null.)
        nameField.setText(nz(b.name));
        emailField.setText(nz(b.email));
        addressField.setText(nz(b.address));

        // in the email box: capital letters become small, and only a-z 0-9 @ . are accepted
        emailField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                // The key that was just typed.
                char ch = e.getKeyChar();
                if (ch >= 'A' && ch <= 'Z') {
                    e.setKeyChar((char) (ch + 32));
                    return;
                }
                // Allowed: a-z, 0-9, @ and . (and control keys like Backspace, which must always work).
                boolean allowed = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')
                        || ch == '@' || ch == '.' || ch < ' ' || ch == '\u007f';
                // consume() = throw the key away, so it never appears in the box.
                if (!allowed) e.consume();
            }
        });

        // Grey example text, shown while a box is empty.
        UI.setPlaceholder(phoneInput.getField(), "1712 345678");
        UI.setPlaceholder(emailField, "name@gmail.com");

        // Add the labels and boxes to the card, one below the other. The number = gap in pixels below.
        body.put(label("Full name"), 6);
        body.put(nameField, 14);
        body.put(label("Mobile number"), 6);
        body.put(phoneInput, 14);
        body.put(label("Email"), 6);
        body.put(emailField, 14);
        body.put(label("Address"), 6);
        body.put(addressField, 20);

        // The Next button runs submit().
        RoundButton next = UI.primaryButtonIconRight("Next", "arrow-right");
        next.addActionListener(e -> submit());
        body.put(UI.left(next), 0);

        // ============================================================
        // LOGIC: Enter key moves to the next box
        //   Enter in Name -> Mobile, Mobile -> Email, Email -> Address.
        //   Enter in Address (the last box) = Next button (submit).
        // ============================================================
        nameField.addActionListener(e -> phoneInput.getField().requestFocusInWindow());
        phoneInput.addActionListener(e -> emailField.requestFocusInWindow());
        emailField.addActionListener(e -> addressField.requestFocusInWindow());
        addressField.addActionListener(e -> submit());

        // ============================================================
        // LOGIC: Where the cursor goes when the page opens
        //   Normal open: Name box. After an error: the box that is wrong (it gets a red border).
        // ============================================================
        JTextField target = nameField;
        if ("name".equals(errorBox)) target = nameField;
        else if ("mobile".equals(errorBox)) target = phoneInput.getField();
        else if ("email".equals(errorBox)) target = emailField;
        else if ("address".equals(errorBox)) target = addressField;
        if (errorBox != null) UI.markAndFocusLater(target, target);
        else UI.focusLater(target);
    }

    // ============================================================
    // LOGIC: Step 1 checks (Next button)
    //   Checks in this order: name not empty, mobile valid (Validator.mobileProblem),
    //   email valid (Validator.isValidGmail), address not empty.
    //   If everything is fine -> onNext.run() goes to Step 2, else the error message is shown.
    // ============================================================
    private void submit() {
        // STEP 1: read what the person typed. trim() removes spaces at both ends; the email is made lowercase.
        String digits = phoneInput.getDigits();
        b.name = nameField.getText().trim();
        b.mobile = digits.isEmpty() ? null : Validator.fullMobile(digits);  // kept even if wrong, so the box is not emptied
        b.email = emailField.getText().trim().toLowerCase();
        b.address = addressField.getText().trim();

        // STEP 2: check the fields one by one. The first problem found is shown together with
        // the name of the wrong box, so that box can be marked red.
        String phoneProblem = Validator.mobileProblem(digits);
        if (b.name.isEmpty()) {
            onFail.accept("Name cannot be empty!", "name");
        } else if (phoneProblem != null) {
            onFail.accept("Please check the mobile number: " + phoneProblem + ".", "mobile");
        } else if (!Validator.isValidGmail(b.email)) {
            onFail.accept("Invalid email! Use only small letters and numbers, and end with @gmail.com.", "email");
        } else if (b.address.isEmpty()) {
            onFail.accept("Address cannot be empty!", "address");
        } else {
            // Everything is valid -> go to step 2.
            onNext.run();
        }
    }

    // null-to-empty helper.
    private static String nz(String x) {
        return x == null ? "" : x;
    }

    // Small helper: a bold label above each box.
    private static JLabel label(String text) {
        return UI.label(text, Font.BOLD, 15, UI.DARK);
    }
}
