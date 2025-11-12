package com.AgroCli.AgroTech.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;

public interface FarmsRepository extends JpaRepository <Farms, Long>, JpaSpecificationExecutor<Farms> {

    List<Farms> findByFarmer(Users farmer);
    List<Farms> findByVillageContainingIgnoreCase(String village);
    List<Farms> findByDistrictContainingIgnoreCase(String district);
    List<Farms> findByStateContainingIgnoreCase(String state);
    List<Farms> findByCropTypeContainingIgnoreCase(String cropType);
    List<Farms> findByCropTypeContainingIgnoreCaseAndVillageContainingAndDistrictContainingAndStateContaining(
            String cropType, String village, String district, String state);
}
