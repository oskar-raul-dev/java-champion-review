package dev.raul.oskar.learning.java.annotationprocessing.usage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.ServiceLoader;
import org.junit.jupiter.api.Test;

/** Lo generado, usado como cualquier otra clase del proyecto. */
class UsageTest {

    private static Order order(int quantity) {
        Order.Line line = new Order_LineBuilder().sku("CAF-0001").quantity(quantity).unitCents(12_000).build();
        return new OrderBuilder().customer("ana").lines(List.of(line)).build();
    }

    @Test
    void theBuildersAreOrdinaryClasses() {
        assertThat(order(2)).isEqualTo(new Order("ana", List.of(new Order.Line("CAF-0001", 2, 12_000)), Optional.empty()));
        assertThatThrownBy(() -> new Order_LineBuilder().sku("CAF-0001").build())
                .isInstanceOf(IllegalStateException.class).hasMessage("Faltan: [quantity, unitCents]");
    }

    @Test
    void serviceLoaderFindsTheProviders() {
        assertThat(ServiceLoader.load(Discount.class)).extracting(d -> d.getClass().getSimpleName())
                .containsExactly("Coupon", "Volume");
        assertThat(Discount.total(order(10))).isEqualTo(12_000);
    }

    @Test
    void theGeneratedSourceStaysInTarget() throws IOException {
        Path source = Path.of("target/generated-sources/annotations", OrderBuilder.class.getName().replace('.', '/') + ".java");
        assertThat(Files.readString(source)).contains("Generado por BuilderProcessor").doesNotContain("reflect");
    }

    @Test
    void theAnnotationLeavesNoTraceInTheClassFile() throws IOException {
        try (InputStream in = Order.class.getResourceAsStream("Order.class")) {
            assertThat(new String(in.readAllBytes(), StandardCharsets.ISO_8859_1)).doesNotContain("GenerateBuilder");
        }
    }
}
