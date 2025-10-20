package com.atlen.cart;

import jakarta.validation.constraints.*;

public record CartUpdateRequest(@Min(1) int quantity) {
}
