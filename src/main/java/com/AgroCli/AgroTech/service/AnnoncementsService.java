package com.AgroCli.AgroTech.service;

import java.util.List;

import com.AgroCli.AgroTech.model.Annoncements;

public interface AnnoncementsService {

    public Annoncements addAnnoncement(Annoncements annoncement);
    public String updateAnnoncement(Annoncements annoncement);
    public String deleteAnnoncement(Annoncements annoncement);
    public List<Annoncements> listAllAnnoncements();
    public List<Annoncements> searchAnnoncements(String type);
    public Annoncements getAnnoncementById(Long annoncementId);
    
}
