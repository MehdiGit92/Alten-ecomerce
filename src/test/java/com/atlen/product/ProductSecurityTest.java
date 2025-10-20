package com.atlen.product;

import com.atlen.account.AccountService;
import com.atlen.account.dto.RegisterRequest;
import com.atlen.security.JwtService;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductSecurityTest {

    @Autowired
    MockMvc mvc;
    @Autowired

    JwtService jwt;
    @Autowired
    AccountService accounts;

    String adminToken, userToken;

    @BeforeEach
    void init() {
        try {
            accounts.register(new RegisterRequest("admin", "Admin", "admin@admin.com", "Admin#123"));
        } catch (Exception ignored) {
        }
        try {
            accounts.register(new RegisterRequest("user", "User", "user@test.com", "Password#123"));
        } catch (Exception ignored) {
        }
        adminToken = jwt.generate("admin@admin.com");
        userToken = jwt.generate("user@test.com");
    }

    @Test
    void createProduct_unauthenticated_401() throws Exception {
        mvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"S1\",\"name\":\"P\",\"category\":\"C\",\"price\":10,\"quantity\":1,\"inventoryStatus\":\"INSTOCK\",\"rating\":3}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProduct_nonAdmin_403() throws Exception {
        mvc.perform(post("/products")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"S1\",\"name\":\"P\",\"category\":\"C\",\"price\":10,\"quantity\":1,\"inventoryStatus\":\"INSTOCK\",\"rating\":3}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void createProduct_admin_201() throws Exception {
        mvc.perform(post("/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"S1\",\"name\":\"P\",\"category\":\"C\",\"price\":10,\"quantity\":1,\"inventoryStatus\":\"INSTOCK\",\"rating\":3}"))
                .andExpect(status().isOk()) // ou 201 selon implémentation
                .andExpect(jsonPath("$.code").value("S1"));
    }
}
