package com.atlen.account;

import com.atlen.account.dto.RegisterRequest;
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
class AuthControllerIT {

    @Autowired
    MockMvc mvc;
    @Autowired
    AccountService accounts;

    @BeforeEach
    void setUp() {
        try {
            accounts.register(new RegisterRequest("user", "User", "user@test.com", "Password#123"));
        } catch (Exception ignored) {
        }
    }

    @Test
    void login_success_returnsToken() throws Exception {
        mvc.perform(post("/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@test.com\",\"password\":\"Password#123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }

    @Test
    void login_wrongPassword_400() throws Exception {
        mvc.perform(post("/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@test.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isBadRequest());
    }
}
