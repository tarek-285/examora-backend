package com.tarek.examora.dtos;

import com.tarek.examora.models.enums.Role;
import lombok.Data;

@Data
public class UserRegistrationDto {
    private String name;
    private String email;
    private String username; // This can serve as their User ID / Login Identifier
    private String password;
    private Role role;
    private String department;
}