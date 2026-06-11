package com.tarek.examora.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentPerformanceDto {
    private Long studentId;
    private String studentName;
    private String courseCode;
    private Double performancePercentage;
}