/**
 * La aplicación: lee la API y usa el servicio. No declara {@code requires} sobre {@code impl}: lo encuentra el
 * ServiceLoader porque {@code impl} está en el module path y provee el servicio (service binding).
 */
module dev.raul.oskar.learning.java.modules.app {
    requires dev.raul.oskar.learning.java.modules.api;

    uses dev.raul.oskar.learning.java.modules.api.PaymentProvider;
}
