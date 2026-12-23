package dev.raul.oskar.learning.java.mapping;

import java.math.BigDecimal;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * Un mapper de MapStruct: una interfaz que el procesador implementa <em>al compilar</em> ({@code ProductMapperImpl} en
 * {@code target/generated-sources/annotations}). Código Java normal, sin reflexión; un campo destino sin origen es un
 * error de compilación ({@code unmappedTargetPolicy = ERROR}).
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductMapper {

    ProductMapper INSTANCE = Mappers.getMapper(ProductMapper.class);

    @Mapping(target = "price", source = "priceCents", qualifiedByName = "centsToPesos")
    ProductDto toDto(ProductEntity entity);

    List<ProductDto> toDtos(List<ProductEntity> entities);

    /** Actualiza una entidad existente desde el DTO; el id y los centavos se tratan aparte. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "priceCents", source = "price", qualifiedByName = "pesosToCents")
    void update(ProductDto dto, @MappingTarget ProductEntity entity);

    @Named("centsToPesos")
    default BigDecimal centsToPesos(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }

    @Named("pesosToCents")
    default long pesosToCents(BigDecimal pesos) {
        return pesos.movePointRight(2).longValueExact();
    }
}
