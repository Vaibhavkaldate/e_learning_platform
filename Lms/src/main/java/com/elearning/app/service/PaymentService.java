package com.elearning.app.service;

import com.elearning.app.exception.NotFoundException;
import com.elearning.app.model.*;
import com.elearning.app.repository.*;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CourseRepository courseRepo;
    private final UserRepository userRepo;
    private final PaymentRepository paymentRepo;
    private final ProgressRepository progressRepo;

    private final RazorpayClient razorpayClient;

    @Value("${razorpay.secret}")
    private String razorpaySecret;

    // ---------------- CREATE ORDER ----------------
    public Map<String, Object> createOrder(Long courseId) throws Exception {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        long amount = Math.round(course.getPrice() * 100);

        JSONObject options = new JSONObject();
        options.put("amount", amount);
        options.put("currency", "INR");

        Order order = razorpayClient.orders.create(options);

        return Map.of(
                "order", order.toString(),
                "course", course
        );
    }

    // ---------------- VERIFY PAYMENT ----------------
    public boolean verifyAndApply(Map<String, String> body, Long courseId, Long userId)
            throws Exception {

        String rOrder = body.get("razorpay_order_id");
        String rPayment = body.get("razorpay_payment_id");
        String rSign = body.get("razorpay_signature");

        String payload = rOrder + "|" + rPayment;
        String expected = hmacSHA256(payload, razorpaySecret);

        if (!expected.equals(rSign)) return false;

        Payment payment = new Payment();
        payment.setRazorpayOrderId(rOrder);
        payment.setRazorpayPaymentId(rPayment);
        payment.setRazorpaySignature(rSign);
        paymentRepo.save(payment);

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        boolean already = user.getSubscriptions().stream()
                .anyMatch(c -> c.getId().equals(courseId));

        if (!already) {
            user.getSubscriptions().add(course);
            userRepo.save(user);

            Progress progress = new Progress();
            progress.setUser(user);
            progress.setCourse(course);
            progressRepo.save(progress);
        }

        return true;
    }

    private String hmacSHA256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] result = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = new StringBuilder();
        for (byte b : result) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
