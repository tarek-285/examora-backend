package com.tarek.examora.models;

import com.tarek.examora.models.enums.QuestionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 🌟 ADDED
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType questionType;

    private String options;
    private String correctAnswer;
    private String mediaUrl;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    @JsonIgnoreProperties("questions") // 🌟 BREAKS INFINITE LOOP: Tells Jackson not to serialize the parent exam's list of questions again
    private Exam exam;
}