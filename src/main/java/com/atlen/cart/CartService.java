package com.atlen.cart;


import com.atlen.account.UserEntity;
import com.atlen.product.ProductEntity;
import com.atlen.product.ProductRepository;
import com.atlen.security.AuthUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.Principal;

@Service
public class CartService {
    private final CartRepository carts;
    private final ProductRepository products;
    private final AuthUserService authUser;

    public CartService(CartRepository c, ProductRepository p, AuthUserService a) {
        this.carts = c;
        this.products = p;
        this.authUser = a;
    }

    public CartView getCart(Principal principal) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        var items = carts.findByUser(u).stream().map(ci -> new CartItemView(ci.getProduct().getId(), ci.getProduct().getCode(), ci.getProduct().getName(), ci.getQuantity(), ci.getProduct().getPrice(), ci.getProduct().getPrice().multiply(new BigDecimal(ci.getQuantity())))).toList();
        var total = items.stream().map(CartItemView::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartView(items, total);
    }

    @Transactional
    public CartView add(Principal principal, Long productId, int qty) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        ProductEntity prod = products.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        var existing = carts.findByUserAndProduct(u, prod).orElse(null);
        if (existing == null) {
            var ci = new CartItemEntity();
            ci.setUser(u);
            ci.setProduct(prod);
            ci.setQuantity(qty);
            carts.save(ci);
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
        return getCart(principal);
    }

    @Transactional
    public CartView updateQty(Principal principal, Long productId, int qty) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        var prod = products.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        var ci = carts.findByUserAndProduct(u, prod).orElseThrow(() -> new RuntimeException("Item not present"));
        ci.setQuantity(qty);
        return getCart(principal);
    }

    @Transactional
    public CartView remove(Principal principal, Long productId) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        var prod = products.findById(productId).orElseThrow(() -> new RuntimeException("Product not found"));
        carts.deleteByUserAndProduct(u, prod);
        return getCart(principal);
    }

    @Transactional
    public void clear(Principal principal) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        carts.deleteByUser(u);
    }
}