package com.elearning.app.service;

import com.elearning.app.model.Course;
import com.elearning.app.model.Lecture;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CourseService {

    Course addCourse(String title, String description, String category, Double price,
                     String createdBy, Integer duration, MultipartFile file);

    List<Course> getAllCourses();
    Course getCourseById(Long id);
    List<Lecture> getLecturesByCourseId(Long courseId);
    Lecture getLectureById(Long id);
    boolean isUserSubscribedToCourse(Long userId, Long courseId);
}
