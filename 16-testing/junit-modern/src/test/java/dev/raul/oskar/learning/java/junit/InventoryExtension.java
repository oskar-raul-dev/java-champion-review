package dev.raul.oskar.learning.java.junit;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Un {@link ParameterResolver}: inyecta un {@link Inventory} ya cargado en cualquier prueba que lo pida como parámetro.
 * Es como Mockito y Spring entregan sus objetos a las pruebas en Jupiter, sin runners. Uno por prueba, guardado en el
 * {@code Store} para que dos parámetros de la misma prueba reciban el mismo.
 */
public final class InventoryExtension implements ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(InventoryExtension.class);

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        return parameter.getParameter().getType() == Inventory.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        return context.getStore(NAMESPACE).computeIfAbsent("inventory",
                key -> new Inventory().put("CAF-0001", 10).put("TAZ-0001", 2), Inventory.class);
    }
}
