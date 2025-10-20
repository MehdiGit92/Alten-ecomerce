package com.atlen.cart;

import jakarta.validation.constraints.*;

public record CartAddRequest(@NotNull Long productId, @Min(1) int quantity) {
}
