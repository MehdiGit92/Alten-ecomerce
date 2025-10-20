
package com.atlen.cart;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/cart")
public class CartController {
    private final CartService service;

    public CartController(CartService s) {
        this.service = s;
    }

    @GetMapping
    public CartView get(Principal p) {
        return service.getCart(p);
    }

    @PostMapping
    public CartView add(Principal p, @Valid @RequestBody CartAddRequest req) {
        return service.add(p, req.productId(), req.quantity());
    }

    @PatchMapping("/{productId}")
    public CartView update(Principal p, @PathVariable Long productId, @Valid @RequestBody CartUpdateRequest req) {
        return service.updateQty(p, productId, req.quantity());
    }

    @DeleteMapping("/{productId}")
    public CartView remove(Principal p, @PathVariable Long productId) {
        return service.remove(p, productId);
    }

    @DeleteMapping
    public void clear(Principal p) {
        service.clear(p);
    }
}
