package com.elearning.app.service;

import com.elearning.app.dto.LoginRequest;

import com.elearning.app.dto.RegisterRequest;
import com.elearning.app.dto.VerifyRequest;
import com.elearning.app.exception.NotFoundException;
import com.elearning.app.model.User;
import com.elearning.app.repository.UserRepository;
import com.elearning.app.security.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private final long ACTIVATION_EXP = 5 * 60 * 1000;  // 5 minutes
    private final long RESET_EXP = 5 * 60 * 1000;        // 5 minutes

    private final String ACTIVATION_SECRET = "A7fH92kLmN83PdQwXyZ804vBnM3sTqRa";
    private final String FORGOT_SECRET = "Qp4L9sK8ZmC7DfR2TgW1VbE6HpN5JxUy";

    // ---------------- REGISTER ----------------
    public Map<String, Object> register(RegisterRequest req) {
        Optional<User> exist = userRepo.findByEmail(req.getEmail());
        if (exist.isPresent()) {
            return Map.of("message", "User Already exists");
        }

        int otp = new Random().nextInt(900000) + 100000;

        Map<String, Object> payload = new HashMap<>();
        payload.put("name", req.getName());
        payload.put("email", req.getEmail());
        payload.put("password", encoder.encode(req.getPassword()));
        payload.put("otp", otp);

        String activationToken = jwtUtil.generateCustomToken(payload, ACTIVATION_SECRET, ACTIVATION_EXP);

        return Map.of(
                "message", "Otp send to your mail",
                "activationToken", activationToken,
                "otp", otp         // remove otp in production
        );
    }

    // ---------------- VERIFY USER ----------------
    public String verifyUser(VerifyRequest req) {
        Claims claims = jwtUtil.validateCustomToken(req.getActivationToken(), ACTIVATION_SECRET);

        int otp = (int) claims.get("otp");
        if (req.getOtp() != otp) return "Wrong Otp";

        User user = User.builder()
                .name((String) claims.get("name"))
                .email((String) claims.get("email"))
                .password((String) claims.get("password"))
                .role("user")
                .mainrole("user")
                .build();

        userRepo.save(user);
        return "User Registered";
    }

    // ---------------- LOGIN ----------------
    public Map<String, Object> login(LoginRequest req) {
        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new NotFoundException("No User with this email"));

        if (!encoder.matches(req.getPassword(), user.getPassword()))
            return Map.of("message", "wrong Password");

        String token = jwtUtil.generateToken(Map.of("_id", user.getId()), 15L * 24 * 60 * 60 * 1000);

        return Map.of(
                "message", "Welcome back " + user.getName(),
                "token", token,
                "user", user
        );
    }

    // ---------------- FORGOT PASSWORD ----------------
    public String forgotPassword(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("No user with this email"));

        String token = jwtUtil.generateCustomToken(
                Map.of("email", email),
                FORGOT_SECRET,
                RESET_EXP
        );

        user.setResetPasswordExpire(System.currentTimeMillis() + RESET_EXP);
        userRepo.save(user);

        return token;
    }

    // ---------------- RESET PASSWORD ----------------
    public String resetPassword(String token, String newPassword) {
        Claims claims = jwtUtil.validateCustomToken(token, FORGOT_SECRET);
        String email = (String) claims.get("email");

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("No user with this email"));

        if (user.getResetPasswordExpire() == null ||
                user.getResetPasswordExpire() < System.currentTimeMillis()) {
            return "Token Expired";
        }

        user.setPassword(encoder.encode(newPassword));
        user.setResetPasswordExpire(null);
        userRepo.save(user);

        return "Password Reset";
    }
}
