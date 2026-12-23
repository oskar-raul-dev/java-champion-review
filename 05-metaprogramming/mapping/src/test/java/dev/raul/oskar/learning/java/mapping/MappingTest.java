package dev.raul.oskar.learning.java.mapping;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.modelmapper.ValidationException;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import tools.jackson.databind.json.JsonMapper;

class MappingTest {

    private static ProductEntity coffee() {
        // una lista mutable: el update de MapStruct la vacía y la rellena en su lugar (con List.of, falla)
        return new ProductEntity(1L, "CAF-0001", "Café de Chiapas", 12_000, new ArrayList<>(List.of("café", "orgánico")));
    }

    /** Lombok modifica el AST de javac: los métodos existen en el bytecode aunque no estén en el fuente. */
    @Nested
    class Lombok {

        @Test
        void gettersSettersAndConstructorsAreGeneratedIntoTheClass() throws Exception {
            assertThat(ProductEntity.class.getMethod("getSku").getReturnType()).isEqualTo(String.class);
            assertThat(ProductEntity.class.getMethod("setPriceCents", long.class)).isNotNull();
            assertThat(ProductEntity.class.getConstructors()).hasSize(2); // @NoArgsConstructor y @AllArgsConstructor
            assertThat(coffee().toString()).contains("sku=CAF-0001").doesNotContain("tags"); // @ToString(exclude)
        }

        @Test
        void equalsByIdOnlyIsWhatJpaEntitiesNeed() {
            ProductEntity a = coffee();
            ProductEntity b = coffee();
            b.setName("otro nombre");
            assertThat(a).isEqualTo(b).hasSameHashCodeAs(b); // misma identidad (id), distinto estado
        }

        @Test
        void dataUsesEveryFieldSoMutatingAKeyLosesIt() {
            CustomerData ana = new CustomerData("ana@example.com", "Ana");
            Set<CustomerData> customers = new HashSet<>(Set.of(ana));
            ana.setName("Ana López"); // cambia el hash
            assertThat(customers.contains(ana)).isFalse(); // ¡está adentro, pero en el balde del hash viejo!
            assertThat(customers).hasSize(1);
        }

        @Test
        void valueIsAnImmutableClassWithBuilderAndWithers() {
            assertThat(Modifier.isFinal(OrderValue.class.getModifiers())).isTrue();
            assertThat(Arrays.stream(OrderValue.class.getMethods()).map(Method::getName)).noneMatch(n -> n.startsWith("set"));
            OrderValue order = OrderValue.builder().customer("ana").sku("CAF-0001").sku("TAZ-0001").totalCents(20_500).build();
            assertThat(order.getSkus()).containsExactly("CAF-0001", "TAZ-0001"); // @Singular: un sku(...) por elemento
            assertThatThrownBy(() -> order.getSkus().add("x")).isInstanceOf(UnsupportedOperationException.class);
            OrderValue copy = order.withCustomer("luis");                     // @With: copia con un campo cambiado
            assertThat(copy).isNotSameAs(order).isNotEqualTo(order);
            assertThat(order.toBuilder().clearSkus().build().getSkus()).isEmpty();
        }

        @Test
        void aRecordReplacesValueButNotItsBuilder() {
            record OrderRecord(String customer, List<String> skus, long totalCents) {
            }
            OrderRecord r = new OrderRecord("ana", List.of("CAF-0001"), 12_000);
            assertThat(r).isEqualTo(new OrderRecord("ana", List.of("CAF-0001"), 12_000)); // equals como @Value
            assertThat(Arrays.stream(OrderRecord.class.getMethods()).map(Method::getName))
                    .doesNotContain("builder", "withCustomer");                           // eso no lo trae un record
        }

        @Test
        void sneakyThrowsHidesACheckedException() {
            assertThat(Sneaky.firstLine("CAF-0001\nTAZ-0001")).isEqualTo("CAF-0001");
            assertThatThrownBy(() -> Sneaky.firstLine("")).isInstanceOf(IOException.class); // sin "throws" en la firma
            assertThat(Arrays.stream(sneakyMethod().getExceptionTypes())).isEmpty();
        }

        private Method sneakyMethod() {
            try {
                return Sneaky.class.getMethod("firstLine", String.class);
            } catch (NoSuchMethodException e) {
                throw new AssertionError(e);
            }
        }
    }

    /** MapStruct genera Java normal al compilar: sin reflexión, y los errores salen en javac. */
    @Nested
    class MapStruct {

        @Test
        void theMapperIsAGeneratedClass() {
            assertThat(ProductMapper.INSTANCE.getClass().getSimpleName()).isEqualTo("ProductMapperImpl");
            ProductDto dto = ProductMapper.INSTANCE.toDto(coffee());
            assertThat(dto).isEqualTo(new ProductDto("CAF-0001", "Café de Chiapas", new BigDecimal("120.00"), List.of("café", "orgánico")));
            assertThat(ProductMapper.INSTANCE.toDtos(List.of(coffee(), coffee()))).hasSize(2);
        }

        @Test
        void mappingTargetUpdatesAnExistingObject() {
            ProductEntity entity = coffee();
            ProductMapper.INSTANCE.update(new ProductDto("CAF-0001", "Café de Veracruz", new BigDecimal("99.50"), List.of()), entity);
            assertThat(entity.getId()).isEqualTo(1L);          // ignorado
            assertThat(entity.getName()).isEqualTo("Café de Veracruz");
            assertThat(entity.getPriceCents()).isEqualTo(9_950);
        }

        @Test
        void theGeneratedSourceIsPlainJava() throws IOException {
            Path impl = Path.of("target/generated-sources/annotations/dev/raul/oskar/learning/java/mapping/ProductMapperImpl.java");
            assertThat(Files.readString(impl)).contains("implements ProductMapper", "new ProductDto(", "centsToPesos(")
                    .doesNotContain("reflect");
        }

        @Test
        void anUnmappedTargetIsACompileError(@TempDir Path out) {
            String source = """
                    import org.mapstruct.*;
                    @Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
                    interface Broken {
                        record Source(String sku) {}
                        record Target(String sku, String name) {}
                        Target map(Source s);
                    }
                    """;
            JavaFileObject file = new SimpleJavaFileObject(URI.create("string:///Broken.java"), JavaFileObject.Kind.SOURCE) {
                @Override
                public CharSequence getCharContent(boolean ignore) {
                    return source;
                }
            };
            DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
            String cp = System.getProperty("java.class.path");
            boolean ok = ToolProvider.getSystemJavaCompiler().getTask(null, null, diagnostics,
                    List.of("-processor", "org.mapstruct.ap.MappingProcessor", "-processorpath", cp, "-cp", cp, "-d", out.toString()),
                    null, List.of(file)).call();
            assertThat(ok).isFalse();
            assertThat(diagnostics.getDiagnostics()).extracting(d -> d.getMessage(null))
                    .anyMatch(m -> m.contains("Unmapped target property: \"name\""));
        }
    }

    /** ModelMapper mapea por reflexión en runtime, adivinando por nombres: los errores aparecen al correr. */
    @Nested
    class ModelMapperAndJackson {

        /** Un JavaBean de destino: ModelMapper trabaja con getters y setters. */
        public static class ProductView {
            private String sku;
            private long price;

            public String getSku() {
                return sku;
            }

            public void setSku(String sku) {
                this.sku = sku;
            }

            public long getPrice() {
                return price;
            }

            public void setPrice(long price) {
                this.price = price;
            }
        }

        @Test
        void theStandardStrategyGuessesWrongInSilence() {
            ModelMapper mapper = new ModelMapper();
            ProductView view = mapper.map(coffee(), ProductView.class);
            assertThat(view.getSku()).isEqualTo("CAF-0001");
            assertThat(view.getPrice()).isEqualTo(12_000); // "price" ← "priceCents": ¡centavos como si fueran pesos!
        }

        @Test
        void theStrictStrategyAndValidateFailAtRuntime() {
            ModelMapper mapper = new ModelMapper();
            mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
            mapper.createTypeMap(ProductEntity.class, ProductView.class);
            assertThatThrownBy(mapper::validate).isInstanceOf(ValidationException.class)
                    .hasMessageContaining("Unmapped destination properties")
                    .hasMessageContaining("ProductView.setPrice()");
        }

        @Test
        void jacksonConvertsBetweenShapes() {
            JsonMapper json = JsonMapper.builder().build();
            ProductDto dto = json.convertValue(Map.of("sku", "TAZ-0001", "name", "Taza", "price", "85.00", "tags", List.of()),
                    ProductDto.class);
            assertThat(dto.price()).isEqualByComparingTo("85.00");
            Map<?, ?> back = json.convertValue(dto, Map.class);
            assertThat(back.get("sku")).isEqualTo("TAZ-0001");
        }

        @Test
        void byHandIsOftenEnough() {
            assertThat(ProductDto.from(coffee())).isEqualTo(ProductMapper.INSTANCE.toDto(coffee()));
        }
    }
}
