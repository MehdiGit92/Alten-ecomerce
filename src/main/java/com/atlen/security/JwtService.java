package com.atlen.security;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    private final Key key;
    private final long exp;

    public JwtService(@Value("${jwt.secret}") String base64Secret,
                      @Value("${jwt.expiration:3600000}") long expirationMs) {

        byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT secret must be >= 256 bits (32 bytes) after Base64 decoding.");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.exp = expirationMs;
    }

    public String generate(String subject) {
        Date now = new Date();
        return io.jsonwebtoken.Jwts.builder()
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String subject(String token) {
        return io.jsonwebtoken.Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
