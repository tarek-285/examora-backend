package com.tarek.examora.dtos;

import com.tarek.examora.models.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionDto {
    private Long id;
    private String questionText;
    private QuestionType questionType;
    private List<String> options; // Handled as an Array for UI rendering mapping loops
    private String correctAnswer;
    private Long examId;
}