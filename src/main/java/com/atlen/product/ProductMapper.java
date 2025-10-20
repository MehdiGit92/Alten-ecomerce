package com.atlen.product;

import com.atlen.product.dto.ProductDto;

public class ProductMapper {
    public static ProductDto toDto(ProductEntity e) {
        return new ProductDto(e.getId(), e.getCode(), e.getName(), e.getDescription(), e.getImage(), e.getCategory(), e.getPrice(), e.getQuantity(), e.getInternalReference(), e.getShellId(), e.getInventoryStatus(), e.getRating(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
