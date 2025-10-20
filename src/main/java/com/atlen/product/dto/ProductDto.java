package com.atlen.product.dto;

import com.atlen.product.InventoryStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductDto(Long id, String code, String name, String description, String image, String category,
                         BigDecimal price, Integer quantity, String internalReference, Long shellId,
                         InventoryStatus inventoryStatus, Integer rating, Instant createdAt, Instant updatedAt) {
}
