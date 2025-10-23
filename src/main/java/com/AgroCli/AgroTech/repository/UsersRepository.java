package com.AgroCli.AgroTech.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.AgroCli.AgroTech.model.Users;
import java.util.List;



public interface UsersRepository extends JpaRepository<Users, Long>{

    Optional<Users> findByPhone(String phone);
    Users findByEmail(String email);
    List<Users> findByName(String name);
}
