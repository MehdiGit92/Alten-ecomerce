package com.atlen.wishlist;

import jakarta.validation.constraints.*;

public record WishlistAddRequest(@NotNull Long productId) {
}
