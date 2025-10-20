package com.atlen.product.dto;

import com.atlen.product.InventoryStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpsertProductDto(@NotBlank String code, @NotBlank String name, String description, String image,
                               @NotBlank String category, @NotNull @DecimalMin("0.0") BigDecimal price,
                               @NotNull @Min(0) Integer quantity, String internalReference, Long shellId,
                               @NotNull InventoryStatus inventoryStatus, @Min(0) @Max(5) Integer rating) {
}
