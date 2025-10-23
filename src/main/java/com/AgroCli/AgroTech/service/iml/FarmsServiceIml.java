package com.AgroCli.AgroTech.service.iml;

import java.util.List;

import org.springframework.stereotype.Service;

import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.repository.FarmsRepository;
import com.AgroCli.AgroTech.service.FarmsService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FarmsServiceIml implements FarmsService {

    private final FarmsRepository farmsRepository;

    @Override
    public Farms addfarmf(Farms farm) {
        
        return farmsRepository.save(farm);
    }

    // @Override
    // public String updatefarm(Farms farm) {
    //     if (!farmsRepository.existsById(farm.getFarm_id())) {
    //         throw new IllegalArgumentException("Farm not found");
    //     }
    //     farmsRepository.saveAndFlush(farm);
    //     return "Farm Successfully Updated";
    // }
    public String updatefarm(Long farmId, Farms farmDetailsFromRequest) {
        // 1. FETCH the existing farm from the database. This is a "managed" entity.
        Farms existingFarm = farmsRepository.findById(farmId)
                .orElseThrow(() -> new EntityNotFoundException("Farm not found with id: " + farmId));

        // 2. UPDATE the properties of the existing farm with the new details.
        existingFarm.setCropType(farmDetailsFromRequest.getCropType());
        existingFarm.setLandArea(farmDetailsFromRequest.getLandArea());
        existingFarm.setSoilType(farmDetailsFromRequest.getSoilType());
        existingFarm.setVillage(farmDetailsFromRequest.getVillage());
        // ... copy all other updatable fields ...

        // 3. SAVE the managed entity that you fetched and updated.
        farmsRepository.saveAndFlush(existingFarm);
        return "Farm Successfully Updated";
    }

    @Override
    public String deletefarm(Long farmId) {
        farmsRepository.deleteById(farmId);
        return "Farm with " + farmId + " Deleted Sucessfully";
    }

    @Override
    public java.util.List<Farms> listAllfarms() {
        return farmsRepository.findAll();
    }

    @Override
    public List<Farms> getFarmsByFarmer(Users farmer) {
        return farmsRepository.findByFarmer(farmer);
    }

    @Override
    public java.util.List<Farms> searchfarms(String cropType, String village, String district, String state) {
        return farmsRepository.findByCropTypeContainingIgnoreCaseAndVillageContainingAndDistrictContainingAndStateContaining(
                cropType, village, district, state);
    }

    @Override
    public Farms getfarmId(Long farmId) {
        return farmsRepository.findById(farmId)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found"));
    }

    @Override
    public java.util.List<Farms> searchfarmsc(String cropType) {
        return farmsRepository.findByCropTypeContainingIgnoreCase(cropType);
    }  

    @Override
    public java.util.List<Farms> searchfarmsv(String village) {
        return farmsRepository.findByVillageContainingIgnoreCase(village);
    }

    @Override
    public java.util.List<Farms> searchfarmsd(String district) {
        return farmsRepository.findByDistrictContainingIgnoreCase(district);
    }

    @Override
    public java.util.List<Farms> searchfarms(String state) {
        return farmsRepository.findByStateContainingIgnoreCase(state);
    }
}
