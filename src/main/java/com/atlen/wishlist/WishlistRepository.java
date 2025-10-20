package com.atlen.wishlist;


import com.atlen.account.UserEntity;
import com.atlen.product.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface WishlistRepository extends JpaRepository<WishlistItemEntity, Long> {
    List<WishlistItemEntity> findByUser(UserEntity u);

    Optional<WishlistItemEntity> findByUserAndProduct(UserEntity u, ProductEntity p);

    void deleteByUserAndProduct(UserEntity u, ProductEntity p);
}
