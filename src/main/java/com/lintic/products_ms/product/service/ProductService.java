package com.lintic.products_ms.product.service;

import com.lintic.products_ms.product.dto.ProductRequest;
import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.entity.ProductEntity;
import com.lintic.products_ms.product.mapper.ProductMapper;
import com.lintic.products_ms.product.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public ProductResponse createProduct(ProductRequest request) {
        log.info("A new create product request has been started with the following data: {}", request);
        ProductEntity product = mapper.toEntity(request.getData().getAttributes());
        ProductEntity saved = repository.save(product);
        log.info("Entity that was saved : {}", saved);
        return mapper.toResponse(saved);
    }

    public ProductResponse getProductById(Long id) {
        log.info("A new get product request by id: {} has been started.", id);
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return mapper.toResponse(product);
    }

    public ProductResponse updateProductById(Long id, ProductRequest request) {
        log.info("A new update product request by id: {} has been started with the following data: {}", id, request);
        ProductEntity existingProduct = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        log.info("Entity that will be updated : {}", existingProduct);
        existingProduct.setName(request.getData().getAttributes().getName());
        existingProduct.setPrice(request.getData().getAttributes().getPrice());
        ProductEntity updated = repository.save(existingProduct);
        log.info("Entity that was updated : {}", updated);
        return mapper.toResponse(updated);
    }

    public void deleteProductById(Long id) {
        log.info("A new delete product request by id: {} has been started. ", id);
        ProductEntity product = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        log.info("Entity that will be deleted : {}", product);
        repository.delete(product);
    }

    public Page<ProductResponse> getAllProducts(int page, int size) {
        log.info("A new get pagination list of products request has been started with the following data: page number: {} , page size:  ", page);
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("id").ascending());
        Page<ProductEntity> productPage = repository.findAll(pageable);
        return productPage.map(mapper::toResponse);
    }
}
