package com.elearning.app.service;

import com.elearning.app.exception.NotFoundException;
import com.elearning.app.model.*;
import com.elearning.app.repository.*;
import com.elearning.app.util.FileStorageService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final CourseRepository courseRepo;
    private final LectureRepository lectureRepo;
    private final UserRepository userRepo;
    private final ProgressRepository progressRepo;

    private final FileStorageService fileStorage;

    // ---------------- CREATE COURSE ----------------
    public String createCourse(String title, String desc, String category,
                               String createdBy, Integer duration,
                               Double price, MultipartFile file)
            throws Exception {

        String filename = fileStorage.storeFile(file);
        String path = "uploads/" + filename;

        Course course = Course.builder()
                .title(title)
                .description(desc)
                .category(category)
                .createdBy(createdBy)
                .duration(duration)
                .price(price)
                .image(path)
                .build();

        courseRepo.save(course);
        return "Course Created Successfully";
    }

    // ---------------- ADD LECTURE ----------------
    public Lecture addLecture(Long courseId, String title, String desc, MultipartFile file)
            throws Exception {

        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("No course with this id"));

        String filename = fileStorage.storeFile(file);
        String path = "uploads/" + filename;

        Lecture lecture = Lecture.builder()
                .title(title)
                .description(desc)
                .videoPath(path)
                .course(course)
                .build();

        lectureRepo.save(lecture);
        return lecture;
    }

    // ---------------- DELETE LECTURE ----------------
    public void deleteLecture(Long id) throws Exception {
        Lecture lecture = lectureRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Lecture not found"));

        fileStorage.deleteFile(lecture.getVideoPath().replace("uploads/", ""));

        lectureRepo.delete(lecture);
    }

    // ---------------- DELETE COURSE ----------------
    public void deleteCourse(Long id) throws Exception {
        Course course = courseRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        if (course.getImage() != null)
            fileStorage.deleteFile(course.getImage().replace("uploads/", ""));

        List<Lecture> lectures = lectureRepo.findByCourseId(id);

        for (Lecture l : lectures) {
            if (l.getVideoPath() != null)
                fileStorage.deleteFile(l.getVideoPath().replace("uploads/", ""));
        }

        lectureRepo.deleteAll(lectures);

        // remove course from all user subscriptions
        List<User> users = userRepo.findAll();
        for (User u : users) {
            u.getSubscriptions().removeIf(c -> Objects.equals(c.getId(), id));
        }
        userRepo.saveAll(users);

        // delete progress
        progressRepo.deleteAll(progressRepo.findByCourseId(id));

        courseRepo.delete(course);
    }

    // ---------------- USERS ----------------
    public List<User> getAllUsersExcept(Long currentUserId) {
        return userRepo.findAll().stream()
                .filter(u -> !Objects.equals(u.getId(), currentUserId))
                .toList();
    }

    public void updateRole(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getRole().equals("user"))
            user.setRole("admin");
        else
            user.setRole("user");

        userRepo.save(user);
    }

    // ---------------- STATS ----------------
    public Map<String, Object> getStats() {
        return Map.of(
                "totalUsers", userRepo.count(),
                "totalCourses", courseRepo.count(),
                "totalLectures", lectureRepo.count()
        );
    }
}
