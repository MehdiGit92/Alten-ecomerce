package com.atlen.cart;

import com.atlen.account.UserEntity;
import com.atlen.product.ProductEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(name = "cart_items", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class CartItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;
    @Setter
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private ProductEntity product;
    @Setter
    @Column(nullable = false)
    private Integer quantity;

}
