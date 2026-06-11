package com.tarek.examora.dtos;

import lombok.Data;
import java.util.Set;

@Data
public class CourseAssignmentDto {
    private Long userId;
    private Set<Long> courseIds;
}
