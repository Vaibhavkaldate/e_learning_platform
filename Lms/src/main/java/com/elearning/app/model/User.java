package com.elearning.app.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    private String role = "user";     // admin / user
    private String mainrole = "user"; // same as Node.js

    private Long resetPasswordExpire;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_course_subscriptions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    private List<Course> subscriptions = new ArrayList<>();
}
