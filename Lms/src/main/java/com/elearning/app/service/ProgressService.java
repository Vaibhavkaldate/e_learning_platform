package com.elearning.app.service;

import com.elearning.app.exception.NotFoundException;
import com.elearning.app.model.*;
import com.elearning.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ProgressRepository progressRepo;
    private final CourseRepository courseRepo;
    private final LectureRepository lectureRepo;

    // ---------------- ADD PROGRESS ----------------
    public String addProgress(Long userId, Long courseId, Long lectureId) {

        Progress progress = progressRepo.findByUserIdAndCourseId(userId, courseId)
                .orElse(null);

        if (progress == null) {
            Course course = courseRepo.findById(courseId)
                    .orElseThrow(() -> new NotFoundException("Course not found"));

            User u = new User();
            u.setId(userId);

            progress = Progress.builder()
                    .course(course)
                    .user(u)
                    .build();
        }

        Lecture lecture = lectureRepo.findById(lectureId)
                .orElseThrow(() -> new NotFoundException("Lecture not found"));

        boolean exists = progress.getCompletedLectures()
                .stream()
                .anyMatch(l -> l.getId().equals(lectureId));

        if (!exists) {
            progress.getCompletedLectures().add(lecture);
            progressRepo.save(progress);
        }

        return "new Progress added";
    }

    // ---------------- GET PROGRESS ----------------
    public Map<String, Object> getProgress(Long userId, Long courseId) {

        Progress progress = progressRepo.findByUserIdAndCourseId(userId, courseId)
                .orElse(null);

        if (progress == null) return Map.of("message", "null");

        List<Lecture> allLectures = lectureRepo.findByCourseId(courseId);
        int total = allLectures.size();
        int completed = progress.getCompletedLectures().size();

        double percent = total == 0 ? 0 : (completed * 100.0) / total;

        return Map.of(
                "courseProgressPercentage", percent,
                "completedLectures", completed,
                "allLectures", total,
                "progress", progress
        );
    }
}
