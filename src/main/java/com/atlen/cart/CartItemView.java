package com.atlen.cart;

import java.math.BigDecimal;

public record CartItemView(Long productId, String code, String name, int quantity, BigDecimal unitPrice,
                           BigDecimal lineTotal) {
}