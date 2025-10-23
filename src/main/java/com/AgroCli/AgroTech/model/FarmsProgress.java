package com.AgroCli.AgroTech.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "farm_progress")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FarmsProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // BIGSERIAL auto-increment
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)   // Many farms can belong to one farmer
    @JoinColumn(name = "farm_id", nullable = false)
    private Farms farm;

    private String stage;

    private String notes;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
