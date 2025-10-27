package com.lintic.products_ms.product.controller;


import com.lintic.products_ms.common.builder.JsonApiErrorResponseBuilder;
import com.lintic.products_ms.product.dto.ProductRequest;
import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.service.ProductService;
import com.lintic.products_ms.common.builder.JsonApiResponseBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Conjunto de operaciones sobre el recurso Product")
public class ProductController {

    private final ProductService productService;

    private final JsonApiResponseBuilder jsonApiResponseBuilder;

    private final JsonApiErrorResponseBuilder jsonApiErrorResponseBuilder;

    @Operation(
            summary = "Crear un producto",
            description = "Crea un nuevo producto.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Creación de producto exitosa", content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "400", description = "Error de validación o de negocio", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @PostMapping(path = "/v1/products", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> createProduct(@Valid @RequestBody ProductRequest productRequest) {

        ProductResponse response = productService.createProduct(productRequest);

        Map<String, Object> responseBody = jsonApiResponseBuilder.buildJsonApiSingleResponse(
                "products",
                response.getId().toString(),
                Map.of("name", response.getName(), "precio", response.getPrice()),
                Map.of("self","/linktic_products/api/v1/products/" + response.getId())
        );

        return ResponseEntity.status(201).body(responseBody);
    }

    @Operation(
            summary = "Obtener un producto a partir de su identificador",
            description = "Retorna un producto específico a partir de su identificador.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Obtención de producto exitosa", content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "404", description = "Resource not found", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @GetMapping(path = "/v1/products/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getProductById(@PathVariable Long id) {
        try {
            ProductResponse response = productService.getProductById(id);

            Map<String, Object> responseBody = jsonApiResponseBuilder.buildJsonApiSingleResponse(
                    "products",
                    response.getId().toString(),
                    Map.of(
                            "name", response.getName(),
                            "price", response.getPrice()),
                    Map.of("self", "/linktic_products/api/v1/products/" + response.getId())
            );

            return ResponseEntity.ok(responseBody);

        } catch (RuntimeException e) {
            Map<String, Object> errorBody = jsonApiErrorResponseBuilder.buildSingleError(HttpStatus.NOT_FOUND, "Resource not found", e.getMessage());
            return ResponseEntity.status(404).body(errorBody);
        }
    }

    @Operation(
            summary = "Actualiza un producto a partir de su identificador",
            description = "Retorna un producto específico actualizado a partir de su identificador.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Actualización de producto exitosa", content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "400", description = "Error de validación o de negocio", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @PatchMapping(path = "/v1/products/{id}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> updateProductById(
            @PathVariable Long id,
            @RequestBody ProductRequest productRequest) {

        ProductResponse response = productService.updateProductById(id, productRequest);

        Map<String, Object> responseBody = jsonApiResponseBuilder.buildJsonApiSingleResponse(
                "products",
                response.getId().toString(),
                Map.of(
                        "name", response.getName(),
                        "price", response.getPrice()),
                Map.of("self","/linktic_products/api/v1/products/" + response.getId())
        );

        return ResponseEntity.ok(responseBody);
    }

    @Operation(
            summary = "Elimina un producto a partir de su identificador",
            description = "Retorna la confirmación del produto eliminado a partir de su identificador.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Eliminación de producto exitosa", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Producto a eliminar no encontrado", content = @Content),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @DeleteMapping(path = "/v1/products/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> deleteProductById(@PathVariable Long id) {
        productService.deleteProductById(id);

        Map<String, Object> response = jsonApiResponseBuilder.buildMetaResponse(Map.of(
                "meta", Map.of(
                        "message", "Producto eliminado exitosamente",
                        "status", 204
                )
        ));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Obtener listado completo de productos",
            description = "Retorna la lista completa de productos con paginación simple.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Eliminación de producto exitosa", content = @Content(schema = @Schema(implementation = Map.class))),
                    @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
            }
    )
    @GetMapping(path = "/v1/products", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> getAllProducts(
            @RequestParam(value = "page[number]", defaultValue = "1") int page,
            @RequestParam(value = "page[size]", defaultValue = "5") int size) {

        Page<ProductResponse> productPage = productService.getAllProducts(page, size);

        List<Map<String, Object>> data = productPage.getContent().stream()
                .map(p -> Map.of(
                        "type", "products",
                        "id", p.getId(),
                        "attributes", Map.of(
                                "name", p.getName(),
                                "price", p.getPrice()
                        )
                ))
                .toList();

        Map<String, Object> response = jsonApiResponseBuilder.buildCollectionResponse(
                data,
                jsonApiResponseBuilder.buildPaginationLinks("/linktic_products/api/v1/products", page, size, productPage.getTotalPages()),
                Map.of()
        );

        return ResponseEntity.ok(response);
    }

}
