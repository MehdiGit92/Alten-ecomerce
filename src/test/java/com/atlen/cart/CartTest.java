package com.atlen.cart;

import com.atlen.account.AccountService;
import com.atlen.account.dto.RegisterRequest;
import com.atlen.product.InventoryStatus;
import com.atlen.product.ProductService;
import com.atlen.product.dto.UpsertProductDto;
import com.atlen.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CartTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired AccountService accounts;
    @Autowired ProductService products;

    String token;
    Long productId;

    @BeforeEach
    void setup() {
        // 1) User
        try {
            accounts.register(new RegisterRequest("user","User","user@test.com","Password#123"));
        } catch (Exception ignored) {}

        // 2) Product (si besoin)
        try {
            var dto = new UpsertProductDto(
                    "SKU-TST","ProduitTest","desc",null,"C",
                    new BigDecimal("10.00"),1,null,null, InventoryStatus.INSTOCK,3
            );
            productId = products.create(dto).id();
        } catch (Exception e) {
            // code déjà utilisé -> récupère un existant en GET /products ou laisse un id connu si tu seeds ailleurs
            productId = 1L;
        }

        // 3) JWT
        token = jwt.generate("user@test.com");
    }

    @Test
    void shouldAddAndManageCartItemsSuccessfully() throws Exception {
        // POST /cart
        mvc.perform(post("/cart")
                        .header("Authorization","Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        // POST /cart (increment)
        mvc.perform(post("/cart")
                        .header("Authorization","Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(5));

        // PATCH /cart/{productId}
        mvc.perform(patch("/cart/" + productId)
                        .header("Authorization","Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].quantity").value(1));

        // DELETE /cart/{productId}
        mvc.perform(delete("/cart/" + productId)
                        .header("Authorization","Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isArray());
    }
}

