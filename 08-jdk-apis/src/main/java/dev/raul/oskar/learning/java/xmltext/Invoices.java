package dev.raul.oskar.learning.java.xmltext;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.TimeZone;

/** Facturas en varios idiomas: los textos en un {@link ResourceBundle} y los datos, con {@link MessageFormat}. */
public final class Invoices {

    /** Sin esto, a quien pide un idioma que falta le llega el del SERVIDOR, no el base. */
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private Invoices() {
    }

    public static List<String> render(Locale locale, String number, int items, BigDecimal total, LocalDate due) {
        // La moneda es un dato del pedido, no del idioma: 100 MXN en Francia siguen siendo 100 MXN
        return render(locale, number, items, total, Currency.getInstance("MXN"), due);
    }

    public static List<String> render(Locale locale, String number, int items, BigDecimal total, Currency currency,
            LocalDate due) {
        ResourceBundle texts = ResourceBundle.getBundle(Invoices.class.getPackageName() + ".Invoice", locale, NO_FALLBACK);
        MessageFormat dueFormat = new MessageFormat(texts.getString("due"), locale);
        var money = java.text.NumberFormat.getCurrencyInstance(locale);
        money.setCurrency(currency);
        dueFormat.setFormatByArgumentIndex(0, money);
        var date = java.text.DateFormat.getDateInstance(java.text.DateFormat.LONG, locale);
        date.setTimeZone(TimeZone.getTimeZone("UTC")); // MessageFormat es anterior a java.time y solo entiende Date
        dueFormat.setFormatByArgumentIndex(1, date);
        return List.of(
                new MessageFormat(texts.getString("title"), locale).format(new Object[] {number}),
                new MessageFormat(texts.getString("items"), locale).format(new Object[] {items}),
                dueFormat.format(new Object[] {total, Date.from(due.atStartOfDay(ZoneOffset.UTC).toInstant())}));
    }
}
