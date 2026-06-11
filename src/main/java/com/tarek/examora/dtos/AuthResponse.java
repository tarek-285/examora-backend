package com.tarek.examora.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String role;
    private String studentId;  // ✅ renamed — this is the username/student ID string
    private String name;
    private String email;
    private String department;



}