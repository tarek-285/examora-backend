package com.tarek.examora.dtos;

import java.util.Map;

public class SubmissionRequest {
    private ExamIdWrapper exam;
    private Map<Long, String> answersMap;

    // Getters and Setters
    public ExamIdWrapper getExam() { return exam; }
    public void setExam(ExamIdWrapper exam) { this.exam = exam; }
    public Map<Long, String> getAnswersMap() { return answersMap; }
    public void setAnswersMap(Map<Long, String> answersMap) { this.answersMap = answersMap; }

    public static class ExamIdWrapper {
        private Long id;
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}