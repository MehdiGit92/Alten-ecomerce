package com.atlen.security;


import com.atlen.account.UserEntity;
import com.atlen.account.UserRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
public class AuthUserService {
    private final UserRepository users;

    public AuthUserService(UserRepository users) {
        this.users = users;
    }

    public UserEntity getCurrentUserOrThrow(Principal p) {
        if (p == null || p.getName() == null) throw new IllegalStateException("No authenticated user");
        return users.findByEmail(p.getName()).orElseThrow(() -> new IllegalStateException("User not found: " + p.getName()));
    }
}