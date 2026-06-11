package com.tarek.examora.dtos;

import com.tarek.examora.models.enums.ExamType;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AvailableExamResponse {
    private Long examId;
    private String examTitle;
    private ExamType examType;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;

    private Long courseId;
    private String courseCode;
    private String courseName;
    private String teacherName;
    private List<QuestionDto> questions;

    // 💡 Explicit No-Args Constructor
    public AvailableExamResponse() {}

    // 💡 Explicit All-Args Constructor matching your StudentService signature exactly
    public AvailableExamResponse(Long examId, String examTitle, ExamType examType, LocalDateTime scheduledTime,
                                 Integer durationMinutes, Long courseId, String courseCode,
                                 String courseName, String teacherName, List<QuestionDto> questions) {
        this.examId = examId;
        this.examTitle = examTitle;
        this.examType = examType;
        this.scheduledTime = scheduledTime;
        this.durationMinutes = durationMinutes;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.teacherName = teacherName;
        this.questions = questions;
    }

    // 💡 Explicit Setter to permanently kill the "cannot find symbol" error
    public void setQuestions(List<QuestionDto> questions) {
        this.questions = questions;
    }
}