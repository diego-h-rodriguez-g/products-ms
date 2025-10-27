package com.lintic.products_ms.product.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Objeto data del recurso producto en formato JSON:API")
public class ProductData {
    @NotBlank
    @Schema(description = "Tipo del recurso")
    private String type;

    @Valid
    @NotNull
    @Schema(description = "Datos del recurso producto")
    private ProductDTO attributes;
}
