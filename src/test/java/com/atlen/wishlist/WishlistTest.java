package com.atlen.wishlist;

import com.atlen.account.AccountService;
import com.atlen.account.dto.RegisterRequest;
import com.atlen.product.InventoryStatus;
import com.atlen.product.ProductService;
import com.atlen.product.dto.UpsertProductDto;
import com.atlen.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class WishlistTest {

    @Autowired
    MockMvc mvc;
    @Autowired
    JwtService jwt;
    @Autowired
    AccountService accounts;
    @Autowired
    ProductService products;

    String token;
    Long productId;

    @BeforeEach
    void setup() {
        // 1) User
        try {
            accounts.register(new RegisterRequest("user", "User", "user@test.com", "Password#123"));
        } catch (Exception ignored) {
        }

        // 2) Product
        try {
            var dto = new UpsertProductDto(
                    "SKU-WL", "ProduitWishlist", "desc", null, "C",
                    new BigDecimal("10.00"), 1, null, null, InventoryStatus.INSTOCK, 3
            );
            productId = products.create(dto).id();
        } catch (Exception e) {
            // si code déjà utilisé, suppose un id connu (adapte si besoin)
            productId = 1L;
        }

        // 3) JWT
        token = jwt.generate("user@test.com");
    }

    @Test
    @DisplayName("shouldMaintainWishlistIdempotencyAndAllowRemoval")
    void shouldMaintainWishlistIdempotencyAndAllowRemoval() throws Exception {
        // 1er ajout
        mvc.perform(post("/wishlist")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + "}"))
                .andExpect(status().isOk());

        // 2e ajout (idempotent)
        mvc.perform(post("/wishlist")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + "}"))
                .andExpect(status().isOk());

        // liste
        mvc.perform(get("/wishlist")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.productId==" + productId + ")]").exists());

        // suppression
        mvc.perform(delete("/wishlist/" + productId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
