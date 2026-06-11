package com.tarek.examora.controllers;

import com.tarek.examora.dtos.QuestionDto;
import com.tarek.examora.models.Exam;
import com.tarek.examora.models.Question;
import com.tarek.examora.models.Result;
import com.tarek.examora.models.Course;
import com.tarek.examora.models.User;
import com.tarek.examora.services.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats(Principal principal) {
        return ResponseEntity.ok(teacherService.getTeacherDashboardStats(principal.getName()));
    }

    @GetMapping("/my-courses")
    public ResponseEntity<Set<Course>> getMyCourses(Principal principal) {
        return ResponseEntity.ok(teacherService.getCoursesByTeacher(principal.getName()));
    }

    @GetMapping("/my-exams")
    public ResponseEntity<List<Exam>> getMyExams(Principal principal) {
        return ResponseEntity.ok(teacherService.getExamsByTeacher(principal.getName()));
    }

    @GetMapping("/my-students")
    public ResponseEntity<List<User>> getMyStudents(
            Principal principal,
            @RequestParam(required = false) String courseCode) {
        return ResponseEntity.ok(teacherService.getStudentsByTeacher(principal.getName(), courseCode));
    }

    @PostMapping("/exams")
    public ResponseEntity<Exam> createExam(@RequestBody Exam exam) {
        return ResponseEntity.ok(teacherService.createExam(exam));
    }

    @PostMapping("/questions")
    public ResponseEntity<Question> addQuestion(@RequestBody QuestionDto dto) {
        return ResponseEntity.ok(teacherService.addQuestionToExam(dto));
    }

    @PutMapping("/results/{resultId}/grade")
    public ResponseEntity<Result> giveMarks(
            @PathVariable Long resultId,
            @RequestParam Double score,
            @RequestParam String feedback) {
        return ResponseEntity.ok(teacherService.evaluateAndSubmitMarks(resultId, score, feedback));
    }

    @GetMapping("/course/{courseId}/reports")
    public ResponseEntity<List<Result>> getCourseReports(@PathVariable Long courseId) {
        return ResponseEntity.ok(teacherService.getCourseExamReports(courseId));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getTeacherCourses() {
        return ResponseEntity.ok(teacherService.getAllRegisteredCourses());
    }
    @GetMapping("/exams/{examId}/questions")
    public ResponseEntity<List<Question>> getExamQuestions(@PathVariable Long examId) {
        return ResponseEntity.ok(teacherService.getQuestionsByExam(examId));
    }

    @PutMapping("/questions/{questionId}")
    public ResponseEntity<Question> editQuestion(@PathVariable Long questionId, @RequestBody QuestionDto dto) {
        return ResponseEntity.ok(teacherService.updateQuestion(questionId, dto));
    }

    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<Void> removeQuestion(@PathVariable Long questionId) {
        teacherService.deleteQuestionFromExam(questionId);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/course-performance")
    public ResponseEntity<List<com.tarek.examora.dtos.StudentPerformanceDto>> getCoursePerformance(
            Principal principal,
            @RequestParam String courseCode) {
        return ResponseEntity.ok(teacherService.getStudentPerformanceByCourse(principal.getName(), courseCode));
    }
    @GetMapping("/pending-submissions")
    public ResponseEntity<List<Result>> getPendingSubmissions(Principal principal) {
        return ResponseEntity.ok(teacherService.getPendingSubmissions(principal.getName()));
    }
}
