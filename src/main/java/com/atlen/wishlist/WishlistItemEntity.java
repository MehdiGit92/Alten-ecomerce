package com.atlen.wishlist;


import com.atlen.account.UserEntity;
import com.atlen.product.ProductEntity;
import jakarta.persistence.*;
import lombok.Setter;

@Entity
@Table(name = "wishlist_items", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class WishlistItemEntity {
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

    public Long getId() {
        return id;
    }

    public UserEntity getUser() {
        return user;
    }

    public ProductEntity getProduct() {
        return product;
    }

}
