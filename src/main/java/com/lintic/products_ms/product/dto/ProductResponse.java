package com.lintic.products_ms.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Respuesta con datos del recurso producto")
public class ProductResponse {
    @Schema(description = "Identificador único del producto")
    private Long id;
    @Schema(description = "Nombre del producto")
    private String name;
    @Schema(description = "Precio del producto")
    private BigDecimal price;
}
