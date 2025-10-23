package com.AgroCli.AgroTech.service;

import java.util.List;

import com.AgroCli.AgroTech.model.FarmsProgress;

public interface FarmProgressService {
    public FarmsProgress createProgress(FarmsProgress progress);
    public String updateProgress(FarmsProgress progress);
    public String deleteProgress(Long progressId);
    public FarmsProgress getProgressById(Long progressId);
    public List<FarmsProgress> getProgressByFarmId(Long farmId);
}
