package com.tarek.examora.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data @NoArgsConstructor @AllArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String action; // e.g., "LOGGED_IN", "CREATED_EXAM", "UPDATED_MARKS"
    private String details;
    private LocalDateTime timestamp;
}
