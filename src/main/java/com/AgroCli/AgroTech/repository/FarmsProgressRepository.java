package com.AgroCli.AgroTech.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.AgroCli.AgroTech.model.FarmsProgress;
import java.time.LocalDateTime;


@Repository
public interface FarmsProgressRepository extends JpaRepository<FarmsProgress, Long> {

    @Query("SELECT fp FROM FarmsProgress fp WHERE fp.farm.farm_id = :farmId")
    List<FarmsProgress> findByFarm_Farm_Id(Long farmId);
    List<FarmsProgress> findByStageContainingIgnoreCase(String stage);
    List<FarmsProgress> findByCreatedAt(LocalDateTime createdAt);
}
