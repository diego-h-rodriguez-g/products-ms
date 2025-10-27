package com.lintic.products_ms.product.dto.product;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
@Schema(description = "Datos del recurso producto")
public class ProductDTO {

    private Long id;

    @NotBlank
    @JsonAlias("nombre")
    @Schema(description = "Nombre del producto")
    private String name;

    @NotNull
    @DecimalMin("0.0")
    @JsonAlias("precio")
    @Schema(description = "Precio del producto")
    private BigDecimal price;
}
