/** La aplicación: usa el dominio y el logging del JDK (por eso requiere java.logging). */
module shop.app {
    requires shop.domain;
    requires java.logging;
}
