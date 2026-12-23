/// Un carrito documentado con **Markdown** [23] (JEP 467).
///
/// - Las líneas se suman con `totalCents()`.
/// - Los enlaces a otros tipos van entre corchetes: [String].
public class Cart {

    /// Crea un carrito vacío.
    public Cart() {
    }

    /// El total en centavos.
    ///
    /// @return siempre `0` en este ejemplo
    public long totalCents() {
        return 0;
    }
}
