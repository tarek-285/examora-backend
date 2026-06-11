package com.tarek.examora.controllers;

import com.tarek.examora.dtos.CourseAssignmentDto;
import com.tarek.examora.dtos.UserRegistrationDto;
import com.tarek.examora.dtos.UserUpdateDto;
import com.tarek.examora.models.Course;
import com.tarek.examora.models.User;
import com.tarek.examora.services.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // Global security check for this controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        return ResponseEntity.ok(adminService.createCourse(course));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(adminService.getAllCourses());
    }

    @PostMapping("/register-user")
    public ResponseEntity<User> registerUser(@RequestBody UserRegistrationDto dto) {
        return ResponseEntity.ok(adminService.registerUser(dto));
    }

    @PostMapping("/assign-courses")
    public ResponseEntity<User> assignCourses(@RequestBody CourseAssignmentDto dto) {
        return ResponseEntity.ok(adminService.assignCoursesToUser(dto));
    }

    @GetMapping("/analytics/performance")
    public ResponseEntity<Map<String, Object>> getSystemAnalytics() {
        System.out.println("Analytics endpoint called successfully!");
        return ResponseEntity.ok(adminService.getSystemAnalytics());
    }

    @GetMapping("/teachers")
    public ResponseEntity<List<User>> getTeachersList() {
        return ResponseEntity.ok(adminService.getAllTeachers());
    }

    @GetMapping("/students")
    public ResponseEntity<List<User>> getStudentsList() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }
    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUserProfile(@PathVariable Long id, @RequestBody UserUpdateDto dto) {
        return ResponseEntity.ok(adminService.updateUser(id, dto));
    }
}