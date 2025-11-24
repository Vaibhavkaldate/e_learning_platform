package com.elearning.app.service.impl;

import com.elearning.app.exception.NotFoundException;
import com.elearning.app.model.Course;
import com.elearning.app.model.Lecture;
import com.elearning.app.repository.CourseRepository;
import com.elearning.app.repository.LectureRepository;
import com.elearning.app.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepo;
    private final LectureRepository lectureRepo;

    private final String uploadDir = "uploads/";

    @Override
    public Course addCourse(String title, String description, String category, Double price,
                            String createdBy, Integer duration, MultipartFile file) {

        if (!new File(uploadDir).exists()) {
            new File(uploadDir).mkdirs();
        }

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        File dest = new File(uploadDir + fileName);

        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("File upload failed");
        }

        Course course = Course.builder()
                .title(title)
                .description(description)
                .category(category)
                .price(price)
                .duration(duration)
                .createdBy(createdBy)
                .image(fileName)
                .build();

        return courseRepo.save(course);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found"));
    }

    @Override
    public List<Lecture> getLecturesByCourseId(Long courseId) {
        return lectureRepo.findByCourseId(courseId);
    }

    @Override
    public Lecture getLectureById(Long id) {
        return lectureRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Lecture not found"));
    }

    @Override
    public boolean isUserSubscribedToCourse(Long userId, Long courseId) {
        // TODO: implement subscription check
        return true;
    }
}
