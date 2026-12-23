/**
 * La API de medios de pago: exporta el contrato y oculta sus utilidades internas. Quien la use puede programar contra
 * {@code PaymentProvider} sin saber qué implementaciones existen.
 */
module dev.raul.oskar.learning.java.modules.api {
    exports dev.raul.oskar.learning.java.modules.api;
    // dev.raul.oskar.learning.java.modules.api.internal NO se exporta: es un detalle de implementación
}
