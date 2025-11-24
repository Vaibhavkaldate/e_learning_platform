package com.elearning.app.controller;

import com.elearning.app.model.Course;
import com.elearning.app.model.Lecture;
import com.elearning.app.model.User;
import com.elearning.app.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/course")
public class CourseController {

    private final CourseService courseService;

    // 📌 Create Course
    @PostMapping("/new")
    public ResponseEntity<?> createCourse(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam Double price,
            @RequestParam String createdBy,
            @RequestParam Integer duration,
            @RequestParam("file") MultipartFile file
    ) {

        Course course = courseService.addCourse(
                title, description, category, price, createdBy, duration, file
        );

        return ResponseEntity.ok(Map.of(
                "message", "Course Created Successfully",
                "course", course
        ));
    }

    // 📌 Get All Courses
    @GetMapping("/all")
    public ResponseEntity<?> getAllCourses() {
        return ResponseEntity.ok(Map.of("courses", courseService.getAllCourses()));
    }

    // 📌 Get Single Course
    @GetMapping("/{id}")
    public ResponseEntity<?> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(Map.of("course", courseService.getCourseById(id)));
    }

    // 📌 Get Lectures of Course
    @GetMapping("/lectures/{courseId}")
    public ResponseEntity<?> fetchLectures(@PathVariable Long courseId) {
        User user = getCurrentUser();

        if (!user.getRole().equalsIgnoreCase("admin") &&
                !courseService.isUserSubscribedToCourse(user.getId(), courseId)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "You are not subscribed to this course"));
        }

        return ResponseEntity.ok(Map.of("lectures", courseService.getLecturesByCourseId(courseId)));
    }

    // 📌 Get Lecture by ID
    @GetMapping("/lecture/{id}")
    public ResponseEntity<?> fetchLecture(@PathVariable Long id) {
        User user = getCurrentUser();
        Lecture lecture = courseService.getLectureById(id);

        Long courseId = lecture.getCourse().getId();

        if (!user.getRole().equalsIgnoreCase("admin") &&
                !courseService.isUserSubscribedToCourse(user.getId(), courseId)) {
            return ResponseEntity.status(403)
                    .body(Map.of("message", "You are not subscribed to this course"));
        }

        return ResponseEntity.ok(Map.of("lecture", lecture));
    }

    // 📌 My Enrolled Courses
    @GetMapping("/my")
    public ResponseEntity<?> getMyCourses() {
        return ResponseEntity.ok(Map.of("courses", getCurrentUser().getSubscriptions()));
    }

    // 🧑 Logged-in user
    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }
}
