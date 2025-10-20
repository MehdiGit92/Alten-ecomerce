package com.atlen.account;

import com.atlen.account.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AccountService(UserRepository u, PasswordEncoder e) {
        this.users = u;
        this.encoder = e;
    }

    @Transactional
    public UserEntity register(RegisterRequest req) {
        if (users.existsByEmail(req.email())) throw new IllegalArgumentException("Email déjà utilisé");
        var u = new UserEntity();
        u.setUsername(req.username());
        u.setFirstname(req.firstname());
        u.setEmail(req.email());
        u.setPasswordHash(encoder.encode(req.password()));
        return users.save(u);
    }

    public boolean verifyPassword(String raw, String hash) {
        return encoder.matches(raw, hash);
    }
}