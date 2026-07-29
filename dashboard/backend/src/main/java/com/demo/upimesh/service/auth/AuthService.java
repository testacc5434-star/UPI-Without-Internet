package com.demo.upimesh.service.auth;

import com.demo.upimesh.domain.dto.AuthResponse;
import com.demo.upimesh.domain.entity.User;
import com.demo.upimesh.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    @Autowired private UserRepository users;

    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    @PostConstruct
    void seedDemoUsers() throws Exception {
        if (users.count() > 0) return;
        users.save(new User("alice@demo", "Alice", hash("1234"), com.demo.upimesh.domain.enums.UserRole.CUSTOMER));
        users.save(new User("bob@demo", "Bob", hash("1234"), com.demo.upimesh.domain.enums.UserRole.CUSTOMER));
        users.save(new User("admin@demo", "Admin", hash("admin"), com.demo.upimesh.domain.enums.UserRole.ADMIN));
    }

    public AuthResponse login(String vpa, String password) throws Exception {
        User user = users.findById(vpa)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!user.getPasswordHash().equals(hash(password))) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        String token = UUID.randomUUID().toString();
        tokens.put(token, vpa);
        return new AuthResponse(token, user.getVpa(), user.getHolderName(), user.getRole());
    }

    public User validateToken(String token) {
        String vpa = tokens.get(token);
        if (vpa == null) throw new IllegalArgumentException("Invalid or expired token");
        return users.findById(vpa).orElseThrow();
    }

    private String hash(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
