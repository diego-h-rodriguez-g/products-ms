package com.lintic.products_ms.product.service;

import com.lintic.products_ms.product.dto.ProductRequest;
import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.dto.product.ProductDTO;
import com.lintic.products_ms.product.dto.product.ProductData;
import com.lintic.products_ms.product.entity.ProductEntity;
import com.lintic.products_ms.product.mapper.ProductMapper;
import com.lintic.products_ms.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    private ProductRequest productRequest;
    private ProductEntity productEntity;
    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {
        ProductDTO productDTO = ProductDTO.builder()
                .id(1L)
                .name("Llavero LinkTIC")
                .price(BigDecimal.TEN)
                .build();

        ProductData productData = new ProductData();
        productData.setType("products");
        productData.setAttributes(productDTO);

        productRequest = ProductRequest.builder()
                .data(productData)
                .build();

        productEntity = new ProductEntity();
        productEntity.setId(productDTO.getId());
        productEntity.setName(productDTO.getName());
        productEntity.setPrice(productDTO.getPrice());

        productResponse = ProductResponse.builder()
                .id(productEntity.getId())
                .name(productEntity.getName())
                .price(productEntity.getPrice())
                .build();
    }

    @Test
    void shouldReturnProductResponseInCreateProduct() {
        when(productMapper.toEntity(any(ProductDTO.class))).thenReturn(productEntity);
        when(productRepository.save(any(ProductEntity.class))).thenReturn(productEntity);
        when(productMapper.toResponse(any(ProductEntity.class))).thenReturn(productResponse);

        ProductResponse response = productService.createProduct(productRequest);

        assertNotNull(response);
        assertEquals(productResponse.getId(), response.getId());
        assertEquals(productResponse.getName(), response.getName());
        verify(productRepository, times(1)).save(any(ProductEntity.class));
    }

    @Test
    void shouldReturnProductResponseInGetProductById() {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(productEntity));
        when(productMapper.toResponse(productEntity)).thenReturn(productResponse);

        ProductResponse response = productService.getProductById(productId);

        assertNotNull(response);
        assertEquals(productId, response.getId());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void throwsExceptionInGetProductById() {
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> productService.getProductById(productId));

        assertEquals("Product not found with id: " + productId, exception.getMessage());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void shouldReturnProductResponseInUpdateProductById() {
        Long productId = 1L;
        ProductEntity existingProduct = new ProductEntity();
        existingProduct.setId(productId);
        existingProduct.setName("Producto Antiguo");
        existingProduct.setPrice(new BigDecimal("10.00"));

        when(productRepository.findById(productId)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(ProductEntity.class))).thenReturn(productEntity);
        when(productMapper.toResponse(any(ProductEntity.class))).thenReturn(productResponse);

        ProductResponse response = productService.updateProductById(productId, productRequest);

        assertNotNull(response);
        assertEquals(productResponse.getName(), response.getName());
        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).save(any(ProductEntity.class));
    }

    @Test
    void throwsExceptionInUpdateProductById() {
        Long nonExistentId = 999L;
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.updateProductById(nonExistentId, productRequest);
        });

        assertEquals("Product not found with id: " + nonExistentId, exception.getMessage());
        verify(productRepository, times(1)).findById(nonExistentId);
        verify(productRepository, never()).save(any(ProductEntity.class));
    }

    @Test
    void verityDeleteProductById() {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(productEntity));
        doNothing().when(productRepository).delete(any(ProductEntity.class));

        productService.deleteProductById(productId);

        verify(productRepository, times(1)).findById(productId);
        verify(productRepository, times(1)).delete(productEntity);
    }

    @Test
    void throwsExceptionInDeleteProductById() {
        Long nonExistentId = 999L;
        when(productRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.deleteProductById(nonExistentId);
        });

        assertEquals("Product not found with id: " + nonExistentId, exception.getMessage());
        verify(productRepository, times(1)).findById(nonExistentId);
        verify(productRepository, never()).delete(any(ProductEntity.class));
    }

    @Test
    void shouldReturnPageProductResponseInGetAllProducts() {
        int page = 5;
        int size = 2;
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        List<ProductEntity> productList = List.of(productEntity);
        Page<ProductEntity> productPage = new PageImpl<>(productList, pageable, productList.size());

        when(productRepository.findAll(pageable)).thenReturn(productPage);
        when(productMapper.toResponse(productEntity)).thenReturn(productResponse);

        Page<ProductResponse> result = productService.getAllProducts(page, size);

        assertNotNull(result);
        assertEquals((page*size)-1, result.getTotalElements());
        assertEquals(result.getContent().getFirst(), productResponse);
        verify(productRepository, times(1)).findAll(pageable);
    }
}