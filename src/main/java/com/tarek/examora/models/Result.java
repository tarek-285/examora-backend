package com.tarek.examora.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    /**
     * 🌟 FIX: Stores the student's answers map.
     * Key: Question ID (Long) -> Value: Student's answer text (String)
     * Using columnDefinition = "TEXT" ensures MySQL allows long descriptive answers!
     */
    @ElementCollection
    @CollectionTable(name = "result_answers", joinColumns = @JoinColumn(name = "result_id"))
    @MapKeyColumn(name = "question_id")
    @Column(name = "student_answer", columnDefinition = "TEXT")
    private Map<Long, String> answersMap;

    private boolean isChallenged = false;

    @Column(columnDefinition = "TEXT") // Also safe for long challenge reasons
    private String challengeReason;

    private Double marksObtained;

    @Column(columnDefinition = "TEXT") // Safe for detailed teacher feedback
    private String teacherFeedback;

    private LocalDateTime gradedAt;
    private LocalDateTime submittedAt;
}