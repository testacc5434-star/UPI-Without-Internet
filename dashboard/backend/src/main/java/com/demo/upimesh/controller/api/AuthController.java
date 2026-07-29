package com.demo.upimesh.controller.api;

import com.demo.upimesh.domain.dto.AuthResponse;
import com.demo.upimesh.domain.dto.LoginRequest;
import com.demo.upimesh.service.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService auth;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) throws Exception {
        return ResponseEntity.ok(auth.login(req.vpa, req.password));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return ResponseEntity.ok(auth.validateToken(token));
    }
}
