package com.AgroCli.AgroTech.service;

import java.util.List;

import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;

public interface FarmsService {

    public Farms addfarmf(Farms farm);
    public String updatefarm(Long farmId, Farms farmDetailsFromRequest);
    public String deletefarm(Long farmId);
    public List<Farms> listAllfarms();
    public List<Farms> getFarmsByFarmer(Users farmer);
    public List<Farms> searchfarms(String cropType, String village, String district, String state);
    public List<Farms> searchfarmsc(String cropType);
    public List<Farms> searchfarmsv(String village);
    public List<Farms> searchfarmsd(String district);
    public List<Farms> searchfarms(String state);
    public Farms getfarmId(Long farmId);
}
