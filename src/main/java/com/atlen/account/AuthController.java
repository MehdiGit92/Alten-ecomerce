package com.atlen.account;


import com.atlen.account.dto.JwtResponse;
import com.atlen.account.dto.LoginRequest;
import com.atlen.account.dto.RegisterRequest;
import com.atlen.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {
    private final AccountService accounts;
    private final UserRepository users;
    private final JwtService jwt;

    public AuthController(AccountService a, UserRepository u, JwtService j) {
        this.accounts = a;
        this.users = u;
        this.jwt = j;
    }

    @PostMapping("/account")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        var u = accounts.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("id", u.getId(), "username", u.getUsername(), "firstname", u.getFirstname(), "email", u.getEmail()));
    }

    @PostMapping("/token")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req) {
        var u = users.findByEmail(req.email()).orElseThrow(() -> new RuntimeException("unknown user"));
        if (!accounts.verifyPassword(req.password(), u.getPasswordHash()))
            throw new RuntimeException("invalid password");
        return ResponseEntity.ok(new JwtResponse(jwt.generate(u.getEmail())));
    }
}


