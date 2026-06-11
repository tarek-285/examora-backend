package com.tarek.examora.models;

import com.tarek.examora.models.enums.ExamType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // 🌟 ADDED
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "exams")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Enumerated(EnumType.STRING)
    private ExamType examType;

    private LocalDateTime scheduledTime;
    private Integer durationMinutes;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    @JsonIgnoreProperties({"exams", "teachers", "students"}) // 🌟 Prevents Course from looping back into exams
    private Course course;

    @OneToMany(mappedBy = "exam", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("exam") // 🌟 BREAKS INFINITE LOOP: Tells Jackson not to serialize the 'exam' field inside the question list
    private List<Question> questions;
}