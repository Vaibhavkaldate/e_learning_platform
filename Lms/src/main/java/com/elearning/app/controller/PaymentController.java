package com.elearning.app.controller;

import com.elearning.app.model.User;
import com.elearning.app.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/course/checkout/{courseId}")
    public ResponseEntity<?> checkout(@PathVariable Long courseId) throws Exception {
        return ResponseEntity.status(201).body(paymentService.createOrder(courseId));
    }

    @PostMapping("/verification/{courseId}")
    public ResponseEntity<?> verifyPayment(
            @PathVariable Long courseId,
            @RequestBody Map<String, String> body
    ) throws Exception {
        User user = getCurrentUser();

        boolean ok = paymentService.verifyAndApply(body, courseId, user.getId());
        if (!ok) return ResponseEntity.status(400).body(Map.of("message", "Payment Failed"));

        return ResponseEntity.ok(Map.of("message", "Course Purchased Successfully"));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
