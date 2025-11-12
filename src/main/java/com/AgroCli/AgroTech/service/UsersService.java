package com.AgroCli.AgroTech.service;

import java.util.List;

import com.AgroCli.AgroTech.model.Users;

public interface UsersService {

    public String createUser(Users farmer);
    public String updateUser(Users farmer);
    public String deleteUser(Long user_id);
    public Users getUser(Long user_id);
    public List<Users> getUsers(String name);
    public List<Users> getAllUser();
    public Users findByEmail(String email);
    public Users findByPhone(String phone);
    public List<Users> searchFarmers(String state, String district, String farmType);
}
