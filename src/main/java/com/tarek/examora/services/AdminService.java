package com.tarek.examora.services;

import com.tarek.examora.dtos.CourseAssignmentDto;
import com.tarek.examora.dtos.UserRegistrationDto;
import com.tarek.examora.dtos.UserUpdateDto;
import com.tarek.examora.models.Course;
import com.tarek.examora.models.User;
import com.tarek.examora.repositories.CourseRepository;
import com.tarek.examora.repositories.ExamRepository;
import com.tarek.examora.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, CourseRepository courseRepository,
                        ExamRepository examRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.examRepository = examRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public User registerUser(UserRegistrationDto dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername()); // Student ID
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(dto.getRole());
        user.setDepartment(dto.getDepartment()); // Map department from registration form
        user.setCourses(new HashSet<>());
        return userRepository.save(user);
    }

    public User assignCoursesToUser(CourseAssignmentDto dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User profile not found"));

        List<Course> courses = courseRepository.findAllById(dto.getCourseIds());
        user.getCourses().addAll(courses);
        return userRepository.save(user);
    }

    /**
     * Complete identity updating engine.
     * Overwrites core attributes and resets the Many-to-Many course assignments.
     */
    public User updateUser(Long id, UserUpdateDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User profile not found with ID: " + id));

        // Overwrite updated profile fields
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setUsername(dto.getUsername()); // Updates Student ID
        user.setDepartment(dto.getDepartment());
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }

        // Synchronize courses relationship safely
        user.getCourses().clear();
        if (dto.getCourseIds() != null && !dto.getCourseIds().isEmpty()) {
            List<Course> targetedCourses = courseRepository.findAllById(dto.getCourseIds());
            user.getCourses().addAll(targetedCourses);
        }

        return userRepository.save(user);
    }

    public List<User> getAllTeachers() {
        return userRepository.findByRole(com.tarek.examora.models.enums.Role.TEACHER);
    }

    public List<User> getAllStudents() {
        return userRepository.findByRole(com.tarek.examora.models.enums.Role.STUDENT);
    }

    public Map<String, Object> getSystemAnalytics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", userRepository.countByRole(com.tarek.examora.models.enums.Role.STUDENT));
        stats.put("totalTeachers", userRepository.countByRole(com.tarek.examora.models.enums.Role.TEACHER));
        stats.put("activeExams", examRepository.count());
        stats.put("avgScore", "0%");
        return stats;
    }
}