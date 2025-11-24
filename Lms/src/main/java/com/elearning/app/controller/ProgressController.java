package com.elearning.app.controller;

import com.elearning.app.model.User;
import com.elearning.app.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @PostMapping("/api/user/progress")
    public ResponseEntity<?> addProgress(
            @RequestParam Long course,
            @RequestParam Long lectureId
    ) {
        User user = getCurrentUser();
        String msg = progressService.addProgress(user.getId(), course, lectureId);
        return ResponseEntity.status(201).body(Map.of("message", msg));
    }

    @GetMapping("/api/user/progress")
    public ResponseEntity<?> getProgress(@RequestParam Long course) {
        User user = getCurrentUser();
        return ResponseEntity.ok(progressService.getProgress(user.getId(), course));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
