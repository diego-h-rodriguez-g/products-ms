package com.lintic.products_ms.product.controller;

import com.lintic.products_ms.common.builder.JsonApiErrorResponseBuilder;
import com.lintic.products_ms.common.builder.JsonApiResponseBuilder;
import com.lintic.products_ms.product.dto.ProductRequest;
import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.dto.product.ProductDTO;
import com.lintic.products_ms.product.dto.product.ProductData;
import com.lintic.products_ms.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @InjectMocks
    private ProductController productController;

    @Mock
    private ProductService productService;

    @Mock
    private JsonApiResponseBuilder jsonApiResponseBuilder;

    @Mock
    private JsonApiErrorResponseBuilder jsonApiErrorResponseBuilder;

    private ProductRequest productRequest;
    private ProductResponse productResponse;
    private Map<String, Object> mockResponseBody;

    @BeforeEach
    void setUp() {
        ProductDTO productDTO = ProductDTO.builder()
                .id(1L)
                .name("Llavero LinkTIC")
                .price(BigDecimal.TEN)
                .build();
        ProductData productData = new ProductData();
        productData.setType("product");
        productData.setAttributes(productDTO);

        productRequest = ProductRequest.builder()
                .data(productData)
                .build();

        productResponse = ProductResponse.builder()
                .id(productDTO.getId())
                .name(productDTO.getName())
                .price(productDTO.getPrice())
                .build();

        mockResponseBody = Map.of(
                "data", Map.of(
                        "type", "products",
                        "id", productResponse.getId(),
                        "attributes", Map.of("nombre", productResponse.getName(), "precio", productResponse.getPrice())
                )
        );
    }

    @Test
    void shouldReturnCreateStatusInCreateProduct() {
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(productResponse);
        when(jsonApiResponseBuilder.buildJsonApiSingleResponse(anyString(), anyString(), anyMap(), anyMap()))
                .thenReturn(mockResponseBody);

        ResponseEntity<Map<String, Object>> response = productController.createProduct(productRequest);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(productService, times(1)).createProduct(any(ProductRequest.class));
    }

    @Test
    void shouldReturnOkStatusInGetProductById() {
        when(productService.getProductById(anyLong())).thenReturn(productResponse);
        when(jsonApiResponseBuilder.buildJsonApiSingleResponse(anyString(), anyString(), anyMap(), anyMap()))
                .thenReturn(mockResponseBody);

        ResponseEntity<Map<String, Object>> response = productController.getProductById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(productService, times(1)).getProductById(1L);
    }

    @Test
    void shouldReturnNotFoundStatusInGetProductById() {
        Long productId = 1L;
        when(productService.getProductById(productId))
                .thenThrow(new RuntimeException("Product not found with id: " + productId));

        Map<String, Object> expectedErrorResponse = Map.of(
                "errors", List.of(
                        Map.of(
                                "status", "404",
                                "title", "Resource not found",
                                "detail", "Product not found with id: " + productId
                        )
                )
        );

        when(jsonApiErrorResponseBuilder.buildSingleError(
                eq(HttpStatus.NOT_FOUND),
                eq("Resource not found"),
                anyString()))
                .thenReturn(expectedErrorResponse);

        ResponseEntity<Map<String, Object>> response = productController.getProductById(productId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().toString().contains("Resource not found"));
        verify(productService, times(1)).getProductById(productId);
    }

    @Test
    void shouldReturnOKStatusInUpdateProductById() {
        when(productService.updateProductById(anyLong(), any(ProductRequest.class))).thenReturn(productResponse);
        when(jsonApiResponseBuilder.buildJsonApiSingleResponse(anyString(), anyString(), anyMap(), anyMap()))
                .thenReturn(mockResponseBody);

        ResponseEntity<Map<String, Object>> response = productController.updateProductById(1L, productRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(productService, times(1)).updateProductById(anyLong(), any(ProductRequest.class));
    }

    @Test
    void shouldReturnOKStatusInDeleteProductById() {
        doNothing().when(productService).deleteProductById(anyLong());

        ResponseEntity<Map<String, Object>> response = productController.deleteProductById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(productService, times(1)).deleteProductById(1L);
    }

    @Test
    void shouldReturnOkStatusInGetAllProducts() {
        int page = 1;
        int size = 5;

        List<ProductResponse> products = List.of(productResponse);

        Page<ProductResponse> productPage = new PageImpl<>(
                products,
                PageRequest.of(page - 1, size),
                products.size()
        );

        Map<String, Object> expectedResponse = Map.of(
                "data", List.of(),
                "links", Map.of(),
                "meta", Map.of()
        );

        when(productService.getAllProducts(page, size)).thenReturn(productPage);
        when(jsonApiResponseBuilder.buildCollectionResponse(any(), any(), any()))
                .thenReturn(expectedResponse);

        ResponseEntity<Map<String, Object>> response =
                productController.getAllProducts(page, size);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(expectedResponse, response.getBody());

        verify(productService, times(1)).getAllProducts(page, size);
        verify(jsonApiResponseBuilder, times(1)).buildCollectionResponse(any(), any(), any());
    }
}