package com.AgroCli.AgroTech.service.iml;

import org.springframework.stereotype.Service;

import com.AgroCli.AgroTech.model.Annoncements;
import com.AgroCli.AgroTech.repository.AnnoncementRepository;
import com.AgroCli.AgroTech.service.AnnoncementsService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnnoncementServiceIml implements AnnoncementsService {

    private final AnnoncementRepository annoncementRepository;

    @Override
    public Annoncements addAnnoncement(Annoncements annoncement) {
        return annoncementRepository.save(annoncement);
    }

    @Override
    public String updateAnnoncement(Annoncements annoncement) {
        if (!annoncementRepository.existsById(annoncement.getAnnouncement_id())) {
            throw new IllegalArgumentException("Annoncement not found");
        }
        annoncementRepository.saveAndFlush(annoncement);
        return "Annoncement Successfully Updated";
    }

    @Override
    public String deleteAnnoncement(Annoncements annoncement) {
        annoncementRepository.delete(annoncement);
        return "Annoncement Deleted Sucessfully";
    }

    @Override
    public java.util.List<Annoncements> listAllAnnoncements() {
        return annoncementRepository.findAll();
    }

    @Override
    public java.util.List<Annoncements> searchAnnoncements(String type) {
        return annoncementRepository.findByType(type);
    }

    @Override
    public Annoncements getAnnoncementById(Long annoncementId) {
        return annoncementRepository.findById(annoncementId)
                .orElseThrow(() -> new IllegalArgumentException("Annoncement not found"));
    }

}
