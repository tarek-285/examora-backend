package com.tarek.examora.controllers;

import com.tarek.examora.dtos.AvailableExamResponse;
import com.tarek.examora.dtos.SubmissionRequest;
import com.tarek.examora.models.Result;
import com.tarek.examora.models.Exam;
import com.tarek.examora.services.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1. LIVE ACTIVE EXAMS
    @GetMapping("/available-exams")
    public ResponseEntity<List<AvailableExamResponse>> getAvailableExams(Principal principal) {
        return ResponseEntity.ok(studentService.getLiveAvailableExams(principal.getName()));
    }

    // 2. UPCOMING EXAMS
    @GetMapping("/upcoming-exams")
    public ResponseEntity<List<AvailableExamResponse>> getUpcomingExams(Principal principal) {
        return ResponseEntity.ok(studentService.getUpcomingExams(principal.getName()));
    }

    // 3. MISSED EXAMS
    @GetMapping("/missed-exams")
    public ResponseEntity<List<AvailableExamResponse>> getMissedExams(Principal principal) {
        return ResponseEntity.ok(studentService.getMissedExams(principal.getName()));
    }

    @GetMapping("/my-courses")
    public ResponseEntity<List<com.tarek.examora.models.Course>> getMyCourses(Principal principal) {
        return ResponseEntity.ok(studentService.getCoursesByStudentUsername(principal.getName()));
    }

    @GetMapping("/my-results")
    public ResponseEntity<List<Result>> getMyResults(Principal principal) {
        return ResponseEntity.ok(studentService.getStudentResultHistoryByUsername(principal.getName()));
    }

    /**
     * 🌟 FIXED: Removed the old duplicate method!
     * This endpoint consumes the structured DTO containing your descriptive descriptive answers map.
     */
    @PostMapping("/submit-exam")
    public ResponseEntity<Result> submitExam(@RequestBody SubmissionRequest request, Principal principal) {
        String username = principal.getName();
        Result finalizedResult = studentService.processExamSubmission(
                request.getExam().getId(),
                username,
                request.getAnswersMap()
        );
        return ResponseEntity.ok(finalizedResult);
    }

    @PostMapping("/results/{resultId}/challenge")
    public ResponseEntity<Result> challengeResult(@PathVariable Long resultId, @RequestParam String reason) {
        return ResponseEntity.ok(studentService.challengeExamResult(resultId, reason));
    }

    @GetMapping("/exams/{examId}")
    public ResponseEntity<AvailableExamResponse> getExamDetails(@PathVariable Long examId, Principal principal) {
        return ResponseEntity.ok(studentService.getExamDetailsForStudent(examId, principal.getName()));
    }


    @GetMapping("/exams/practice")
    public ResponseEntity<List<Exam>> getPracticeExams() {
        return ResponseEntity.ok(studentService.getPracticeExamsList());
    }

    @GetMapping("/results/{resultId}/download-certificate")
    public void downloadCertificate(@PathVariable Long resultId, jakarta.servlet.http.HttpServletResponse response) throws IOException {
        Result result = studentService.getResultForCertificate(resultId);
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=certificate.pdf");

        com.lowagie.text.Document document = new com.lowagie.text.Document();
        com.lowagie.text.pdf.PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        document.add(new com.lowagie.text.Paragraph("EXAMORA EDUCATIONAL CERTIFICATE"));
        document.add(new com.lowagie.text.Paragraph("Student Name: " + result.getStudent().getName()));
        document.add(new com.lowagie.text.Paragraph("Exam Completed: " + result.getExam().getTitle()));
        document.add(new com.lowagie.text.Paragraph("Grade: " + result.getMarksObtained()));
        document.close();
    }
    // Add this to StudentController.java
    @GetMapping("/exams/{examId}/practice")
    public ResponseEntity<AvailableExamResponse> getPracticeExamDetails(@PathVariable Long examId, Principal principal) {
        return ResponseEntity.ok(studentService.getPracticeExamDetails(examId, principal.getName()));
    }
}