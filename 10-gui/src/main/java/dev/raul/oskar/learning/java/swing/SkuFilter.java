package dev.raul.oskar.learning.java.swing;

import java.util.Locale;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

/** Un campo que solo admite lo que puede ser un SKU ({@code AAA-0000}), en mayúsculas. También filtra lo que se pega. */
public final class SkuFilter extends DocumentFilter {

    private static final String PATTERN = "[A-Z]{0,3}|[A-Z]{3}-\\d{0,4}";

    @Override
    public void insertString(FilterBypass bypass, int offset, String text, AttributeSet style)
            throws BadLocationException {
        replace(bypass, offset, 0, text, style);
    }

    @Override
    public void replace(FilterBypass bypass, int offset, int length, String text, AttributeSet style)
            throws BadLocationException {
        String upper = text == null ? "" : text.toUpperCase(Locale.ROOT);
        String current = bypass.getDocument().getText(0, bypass.getDocument().getLength());
        if (new StringBuilder(current).replace(offset, offset + length, upper).toString().matches(PATTERN)) {
            super.replace(bypass, offset, length, upper, style);
        }
    }
}
