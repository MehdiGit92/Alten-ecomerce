package com.atlen.wishlist;


import com.atlen.account.UserEntity;
import com.atlen.product.ProductRepository;
import com.atlen.security.AuthUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.List;

@Service
public class WishlistService {
    private final WishlistRepository repo;
    private final ProductRepository products;
    private final AuthUserService authUser;

    public WishlistService(WishlistRepository r, ProductRepository p, AuthUserService a) {
        this.repo = r;
        this.products = p;
        this.authUser = a;
    }

    public List<WishlistItemView> list(Principal principal) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        return repo.findByUser(u).stream().map(w -> new WishlistItemView(w.getProduct().getId(), w.getProduct().getCode(), w.getProduct().getName())).toList();
    }

    @Transactional
    public List<WishlistItemView> add(Principal principal, Long productId) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        var prod = products.findById(productId).orElseThrow(() -> new RuntimeException("product not found"));
        if (repo.findByUserAndProduct(u, prod).isEmpty()) {
            var w = new WishlistItemEntity();
            w.setUser(u);
            w.setProduct(prod);
            repo.save(w);
        }
        return list(principal);
    }

    @Transactional
    public List<WishlistItemView> remove(Principal principal, Long productId) {
        UserEntity u = authUser.getCurrentUserOrThrow(principal);
        var prod = products.findById(productId).orElseThrow(() -> new RuntimeException("product not found"));
        repo.deleteByUserAndProduct(u, prod);
        return list(principal);
    }
}
