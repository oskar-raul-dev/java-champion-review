/**
 * Las implementaciones de los medios de pago. No exporta nada: sus clases solo se alcanzan a través del servicio.
 * {@code requires transitive}: quien lea este módulo lee también la API (sus firmas públicas la usan).
 */
module dev.raul.oskar.learning.java.modules.impl {
    requires transitive dev.raul.oskar.learning.java.modules.api;

    provides dev.raul.oskar.learning.java.modules.api.PaymentProvider
            with dev.raul.oskar.learning.java.modules.impl.CardProvider,
                 dev.raul.oskar.learning.java.modules.impl.CashProvider;
}
