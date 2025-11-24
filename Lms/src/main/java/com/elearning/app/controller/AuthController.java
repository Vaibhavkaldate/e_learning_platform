package com.elearning.app.controller;



import com.elearning.app.dto.*;

import com.elearning.app.model.User;
import com.elearning.app.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        Map<String, Object> res = authService.register(req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyRequest req) {
        String msg = authService.verifyUser(req);
        return ResponseEntity.ok(Map.of("message", msg));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        Map<String, Object> res = authService.login(req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/me")
    public ResponseEntity<?> myProfile() {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ResponseEntity.ok(Map.of("user", user));
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgot(@RequestBody Map<String, String> req) {
        String token = authService.forgotPassword(req.get("email"));
        return ResponseEntity.ok(Map.of("message", "Reset Password Link sent", "token", token));
    }

    @PostMapping("/reset")
    public ResponseEntity<?> reset(@RequestParam String token, @RequestBody Map<String, String> req) {
        String msg = authService.resetPassword(token, req.get("password"));
        return ResponseEntity.ok(Map.of("message", msg));
    }
}
