package com.pramod.sourcing.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type; // PRICE_DROP or LATE_DELIVERY
    @Column(unique = true)
    private String message;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Alert() {}
    public Alert(String type, String message) { this.type = type; this.message = message; }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
