package com.lintic.products_ms.product.mapper;

import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.dto.product.ProductDTO;
import com.lintic.products_ms.product.entity.ProductEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapperImpl(); // MapStruct genera esta implementación

    @Test
    void shouldReturnProductEntityInToEntity() {
        ProductDTO dto = ProductDTO.builder()
                .id(1L)
                .name("Producto de prueba")
                .price(BigDecimal.TEN)
                .build();

        ProductEntity entity = mapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals(dto.getId(), entity.getId());
        assertEquals(dto.getName(), entity.getName());
        assertEquals(dto.getPrice(), entity.getPrice());
    }

    @Test
    void shouldReturnProductResponseInToResponse() {
        ProductEntity entity = new ProductEntity();
        entity.setId(1L);
        entity.setName("Producto de prueba");
        entity.setPrice(new BigDecimal("19.99"));

        ProductResponse response = mapper.toResponse(entity);

        assertNotNull(response);
        assertEquals(entity.getId(), response.getId());
        assertEquals(entity.getName(), response.getName());
        assertEquals(entity.getPrice(), response.getPrice());
    }
}