package com.example.ecomm2.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {

    private final String SECRET_KEY = "mysecretkeymysecretkeymysecretkey123";
    private final long EXPIRATION_TIME = 86400000; // 24 hours in milliseconds

    // Simple token storage (username -> token)
    private final Map<String, String> tokenStore = new HashMap<>();

    /**
     * Generates a simple base64 encoded token
     */
    public String generateToken(String username) {
        String tokenData = username + ":" + (System.currentTimeMillis() + EXPIRATION_TIME) + ":" + SECRET_KEY;
        String token = Base64.getEncoder().encodeToString(tokenData.getBytes());
        tokenStore.put(username, token);
        return token;
    }

    /**
     * Extracts username from token
     */
    public String extractUsername(String token) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");
            return parts[0]; // First part is username
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Validates the token
     */
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");

            if (parts.length != 3) return false;

            String username = parts[0];
            long expirationTime = Long.parseLong(parts[1]);
            String secretKey = parts[2];

            // Check if token is expired
            if (System.currentTimeMillis() > expirationTime) {
                tokenStore.remove(username); // Clean up expired token
                return false;
            }

            // Check if secret key matches
            if (!SECRET_KEY.equals(secretKey)) {
                return false;
            }

            // Check if token exists in our store
            return token.equals(tokenStore.get(username));

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Removes token from store (logout functionality)
     */
    public void invalidateToken(String username) {
        tokenStore.remove(username);
    }
}