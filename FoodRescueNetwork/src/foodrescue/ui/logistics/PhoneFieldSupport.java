package foodrescue.ui.logistics;
 
import foodrescue.util.FieldValidation;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AbstractDocument;
 
/**
 * Live phone-field validation for the Logistics screens. Blocks characters the phone rule never
 * accepts, stops typing past 15 digits, and shows the rule's message under the field as the user types.
 */
final class PhoneFieldSupport {
    private static final String ALLOWED = "0123456789 ().-";
    private static final int MAX_DIGITS = 15;
 
    private PhoneFieldSupport() {}
 
    /** Attach to a text field. The error label is optional (may be null); it turns red while invalid. */
    static void install(JTextField field, JLabel errorLabel, Runnable onValidityChange) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                replace(fb, offset, 0, text, attrs);
            }
 
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text == null) text = "";
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                StringBuilder next = new StringBuilder(current);
                next.replace(offset, offset + length, text);
                if (isAcceptable(next.toString())) super.replace(fb, offset, length, text, attrs);
                // otherwise the keystroke is ignored, so an invalid character never appears
            }
        });
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
 
            private void refresh() {
                boolean valid = isValid(field.getText());
                if (errorLabel != null) {
                    boolean empty = field.getText().isBlank();
                    errorLabel.setForeground(new Color(0xC62828));
                    errorLabel.setText(valid || empty ? " " : "Enter a phone number with 7 to 15 digits.");
                }
                if (onValidityChange != null) onValidityChange.run();
            }
        };
        field.getDocument().addDocumentListener(listener);
    }
 
    /** What may be typed: an optional leading +, allowed characters, at most 15 digits. */
    static boolean isAcceptable(String text) {
        int digits = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '+' && i == 0) continue;
            if (ALLOWED.indexOf(c) < 0) return false;
            if (Character.isDigit(c) && ++digits > MAX_DIGITS) return false;
        }
        return true;
    }
 
    /** True when the shared model rule would accept the text. */
    static boolean isValid(String text) {
        try {
            FieldValidation.phone(text.trim());
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
 