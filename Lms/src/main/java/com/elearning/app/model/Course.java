package com.elearning.app.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "courses")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 3000)
    private String description;

    // CHANGED from imagePath → image
    private String image;

    private Double price;
    private Integer duration;

    private String category;
    private String createdBy;

    private LocalDateTime createdAt = LocalDateTime.now();
}
