package com.lintic.products_ms.product.mapper;

import com.lintic.products_ms.product.dto.ProductResponse;
import com.lintic.products_ms.product.dto.product.ProductDTO;
import com.lintic.products_ms.product.entity.ProductEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface  ProductMapper {
    ProductEntity toEntity(ProductDTO request);

    ProductResponse toResponse(ProductEntity entity);
}
