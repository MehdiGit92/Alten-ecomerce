package com.atlen.product;

import com.atlen.product.dto.ProductDto;
import com.atlen.product.dto.UpsertProductDto;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository r) {
        this.repo = r;
    }

    public Page<ProductDto> list(String q, String category, BigDecimal minPrice, BigDecimal maxPrice, InventoryStatus status, Pageable pageable) {
        Specification<ProductEntity> spec = Specification.anyOf(ProductSpecifications.textSearch(q)).and(ProductSpecifications.categoryEquals(category)).and(ProductSpecifications.priceGte(minPrice)).and(ProductSpecifications.priceLte(maxPrice)).and(ProductSpecifications.statusEquals(status));
        return repo.findAll(spec, pageable).map(ProductMapper::toDto);
    }

    public Optional<ProductDto> get(Long id) {
        return repo.findById(id).map(ProductMapper::toDto);
    }

    @Transactional
    public ProductDto create(UpsertProductDto in) {
        if (repo.findByCode(in.code()).isPresent()) throw new IllegalArgumentException("Product code already used");
        var e = new ProductEntity();
        apply(e, in);
        return ProductMapper.toDto(repo.save(e));
    }

    @Transactional
    public ProductDto update(Long id, UpsertProductDto in) {
        var e = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
        if (!e.getCode().equals(in.code()) && repo.findByCode(in.code()).isPresent())
            throw new IllegalArgumentException("Product code already used");
        apply(e, in);
        return ProductMapper.toDto(repo.save(e));
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new RuntimeException("Product not found\n");
        repo.deleteById(id);
    }

    private void apply(ProductEntity e, UpsertProductDto in) {
        e.setCode(in.code());
        e.setName(in.name());
        e.setDescription(in.description());
        e.setImage(in.image());
        e.setCategory(in.category());
        e.setPrice(in.price());
        e.setQuantity(in.quantity());
        e.setInternalReference(in.internalReference());
        e.setShellId(in.shellId());
        e.setInventoryStatus(in.inventoryStatus());
        e.setRating(in.rating());
    }
}
