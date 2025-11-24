package com.elearning.app.controller;

import com.elearning.app.model.User;
import com.elearning.app.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/course/new")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createCourse(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam String createdBy,
            @RequestParam Integer duration,
            @RequestParam Double price,
            @RequestParam MultipartFile file
    ) throws Exception {
        return ResponseEntity.status(201).body(
                Map.of("message", adminService.createCourse(title, description, category, createdBy, duration, price, file))
        );
    }

    @PostMapping("/course/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addLecture(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam MultipartFile file
    ) throws Exception {
        return ResponseEntity.ok(Map.of(
                "message", "Lecture Added",
                "lecture", adminService.addLecture(id, title, description, file)
        ));
    }

    @DeleteMapping("/lecture/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteLecture(@PathVariable Long id) throws Exception {
        adminService.deleteLecture(id);
        return ResponseEntity.ok(Map.of("message", "Lecture Deleted"));
    }

    @DeleteMapping("/course/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) throws Exception {
        adminService.deleteCourse(id);
        return ResponseEntity.ok(Map.of("message", "Course Deleted"));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUsers() {
        User admin = getCurrentUser();
        return ResponseEntity.ok(Map.of("users", adminService.getAllUsersExcept(admin.getId())));
    }

    @PutMapping("/user/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateRole(@PathVariable Long id) {
        adminService.updateRole(id);
        return ResponseEntity.ok(Map.of("message", "Role updated"));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> stats() {
        return ResponseEntity.ok(Map.of("stats", adminService.getStats()));
    }

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
