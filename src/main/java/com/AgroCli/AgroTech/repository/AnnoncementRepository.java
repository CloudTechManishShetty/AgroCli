package com.AgroCli.AgroTech.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.AgroCli.AgroTech.model.Annoncements;

public interface AnnoncementRepository extends JpaRepository<Annoncements, Long> {

    // Find announcements that are still valid
    List<Annoncements> findByExpiryDateAfter(LocalDateTime now);

    // Find by type (e.g., WEATHER, ALERT, Government, General)
    List<Annoncements> findByType(String type);
}
