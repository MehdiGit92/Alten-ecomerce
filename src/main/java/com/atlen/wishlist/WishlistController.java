package com.atlen.wishlist;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {
    private final WishlistService service;

    public WishlistController(WishlistService s) {
        this.service = s;
    }

    @GetMapping
    public List<WishlistItemView> list(Principal p) {
        return service.list(p);
    }

    @PostMapping
    public List<WishlistItemView> add(Principal p, @Valid @RequestBody WishlistAddRequest req) {
        return service.add(p, req.productId());
    }

    @DeleteMapping("/{productId}")
    public List<WishlistItemView> remove(Principal p, @PathVariable Long productId) {
        return service.remove(p, productId);
    }
}