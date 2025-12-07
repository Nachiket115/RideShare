package com.example.RideShare.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long jwtExpirationMs;

    public String extractUsername(String token) {
        String[] parts = decode(token);
        return parts[0];
    }

    public String extractRole(String token) {
        String[] parts = decode(token);
        return parts[1];
    }

    public String generateToken(UserDetails userDetails, String role) {
        long expiry = System.currentTimeMillis() + jwtExpirationMs;
        String raw = userDetails.getUsername() + "|" + role + "|" + expiry;
        String withSecret = raw + "|" + secret.hashCode();
        return Base64.getEncoder().encodeToString(withSecret.getBytes(StandardCharsets.UTF_8));
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String[] parts = decode(token);
            String username = parts[0];
            long expiry = Long.parseLong(parts[2]);
            String secretHash = parts[3];

            boolean notExpired = expiry > System.currentTimeMillis();
            boolean usernameMatches = username.equals(userDetails.getUsername());
            boolean secretMatches = secretHash.equals(String.valueOf(secret.hashCode()));

            return notExpired && usernameMatches && secretMatches;
        } catch (Exception e) {
            return false;
        }
    }

    private String[] decode(String token) {
        byte[] decodedBytes = Base64.getDecoder().decode(token);
        String raw = new String(decodedBytes, StandardCharsets.UTF_8);
        return raw.split("\\|");
    }
}
