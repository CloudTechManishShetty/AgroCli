package com.AgroCli.AgroTech.service.iml;

import java.util.List;

import org.springframework.stereotype.Service;

import com.AgroCli.AgroTech.model.FarmsProgress;
import com.AgroCli.AgroTech.repository.FarmsProgressRepository;
import com.AgroCli.AgroTech.service.FarmProgressService;

@Service
public class FarmProgressIml implements FarmProgressService {

    private final FarmsProgressRepository repository;
    public FarmProgressIml(FarmsProgressRepository repository) {
        this.repository = repository;
    }
    @Override
    public FarmsProgress createProgress(FarmsProgress progress) {
        return repository.save(progress);
    }

    @Override
    public String updateProgress(FarmsProgress progress) {
        if (!repository.existsById(progress.getId())) {
            throw new IllegalArgumentException("Progress not found");
        }
        repository.saveAndFlush(progress);
        return "Progress Successfully Updated";
    }

    @Override
    public String deleteProgress(Long progressId) {
        repository.deleteById(progressId);
        return "Progress with " + progressId + " Deleted Sucessfully";
    }

    @Override
    public FarmsProgress getProgressById(Long progressId) {
        return repository.findById(progressId)
                .orElseThrow(() -> new IllegalArgumentException("Progress not found"));
    }

    @Override
    public List<FarmsProgress> getProgressByFarmId(Long farmId) {
        return repository.findByFarm_Farm_Id(farmId);
    }

}
