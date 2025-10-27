package com.lintic.products_ms.product.repository;

import com.lintic.products_ms.product.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
}
