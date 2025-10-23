package com.AgroCli.AgroTech.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "announcements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Annoncements {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long announcement_id;

    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String message;

    private String type;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime expiryDate;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}