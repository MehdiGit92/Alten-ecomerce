
package com.atlen.cart;

import com.atlen.account.UserEntity;
import com.atlen.product.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface CartRepository extends JpaRepository<CartItemEntity, Long> {
    List<CartItemEntity> findByUser(UserEntity u);

    Optional<CartItemEntity> findByUserAndProduct(UserEntity u, ProductEntity p);

    void deleteByUserAndProduct(UserEntity u, ProductEntity p);

    void deleteByUser(UserEntity u);
}