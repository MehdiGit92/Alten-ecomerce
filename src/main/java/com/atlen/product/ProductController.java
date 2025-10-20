package com.atlen.product;

import com.atlen.product.dto.ProductDto;
import com.atlen.product.dto.UpsertProductDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Page<ProductDto> getProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) InventoryStatus status,
            Pageable pageable
    ) {
        return productService.list(q, category, minPrice, maxPrice, status, pageable);
    }

    @GetMapping("/{id}")
    public Optional<ProductDto> getProductById(@PathVariable Long id) {
        return productService.get(id);
    }

    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @PostMapping
    public ProductDto createProduct(@Valid @RequestBody UpsertProductDto dto) {
        return productService.create(dto);
    }

    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @PutMapping("/{id}")
    public ProductDto updateProduct(@PathVariable Long id, @Valid @RequestBody UpsertProductDto dto) {
        return productService.update(id, dto);
    }

    @PreAuthorize("authentication.name == 'admin@admin.com'")
    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.delete(id);
    }
}
