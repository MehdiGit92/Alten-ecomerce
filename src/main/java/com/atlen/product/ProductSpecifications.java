package com.atlen.product;

import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {
    public static Specification<ProductEntity> textSearch(String q) {
        if (q == null || q.isBlank()) return null;
        String like = "%" + q.toLowerCase() + "%";
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("code")), like),
                cb.like(cb.lower(root.get("description")), like),
                cb.like(cb.lower(root.get("category")), like)
        );
    }

    public static Specification<ProductEntity> categoryEquals(String category) {
        if (category == null || category.isBlank()) return null;
        return (root, cq, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<ProductEntity> priceGte(BigDecimal min) {
        if (min == null) return null;
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    public static Specification<ProductEntity> priceLte(BigDecimal max) {
        if (max == null) return null;
        return (root, cq, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    public static Specification<ProductEntity> statusEquals(InventoryStatus st) {
        if (st == null) return null;
        return (root, cq, cb) -> cb.equal(root.get("inventoryStatus"), st);
    }
}
