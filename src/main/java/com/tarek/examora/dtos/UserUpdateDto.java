package com.tarek.examora.dtos;

import com.tarek.examora.models.enums.Role;
import lombok.Data;
import java.util.Set;

@Data
public class UserUpdateDto {
    private String name;
    private String email;
    private String username; // Student ID updates
    private String department;
    private Role role;
    private Set<Long> courseIds; // Captures all selected course primary keys to map/assign
}