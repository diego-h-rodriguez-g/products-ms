package com.lintic.products_ms.product.dto;

import com.lintic.products_ms.product.dto.product.ProductData;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Builder
@Data
@Schema(description = "Recurso producto en formato JSON:API")
public class ProductRequest {

    @Valid
    @NotNull
    @Schema(description = "Objeto data del recurso producto en formato JSON:API")
    private ProductData data;
}
