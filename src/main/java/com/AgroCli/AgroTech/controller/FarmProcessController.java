package com.AgroCli.AgroTech.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.FarmsProgress;
import com.AgroCli.AgroTech.service.FarmProgressService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/farmprocess")
public class FarmProcessController {

    private final FarmProgressService farmProgressService;
    public FarmProcessController(FarmProgressService farmProgressService) {
        this.farmProgressService = farmProgressService;
    }

    @PostMapping
    public ResponseEntity<FarmsProgress> addFarmProcess(@RequestBody FarmsProgress farmProgress) {
        FarmsProgress savedProcess = farmProgressService.createProgress(farmProgress);
        return ResponseEntity.ok(savedProcess);
    }

    @GetMapping("/farm/{farmId}")
	public ResponseEntity<List<FarmsProgress>> getProgressByFarmId(@PathVariable Long farmId) {
		return ResponseEntity.ok(farmProgressService.getProgressByFarmId(farmId));
	}
    
}
