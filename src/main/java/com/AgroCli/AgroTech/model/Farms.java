package com.AgroCli.AgroTech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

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
@Table(name = "farms")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Farms {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long farm_id;

    @ManyToOne(fetch = FetchType.EAGER)   // Many farms can belong to one farmer
    @JoinColumn(name = "farmer_id", nullable = false)
    private Users farmer;

    private String village;

    private String district;

    private String pincode;

    private String state;

    @JsonProperty("crop_Type")
    private String cropType;

    private BigDecimal landArea;

    private LocalDateTime createdAt;

    @JsonProperty("soil_Type")
    private String soilType;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
