package com.AgroCli.AgroTech.service.iml;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.repository.UsersRepository;
import com.AgroCli.AgroTech.service.UsersService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersServiceIml implements UsersService {

    private final UsersRepository usersRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public String createUser(Users farmer) {
        if (usersRepository.findByPhone(farmer.getPhone()).isPresent()) {
            throw new IllegalArgumentException("Phone Number already exists !");
        }
        farmer.setPassword(passwordEncoder.encode(farmer.getPassword()));
        usersRepository.save(farmer);
        return "Farmer Registered Successfully";
    }

    @Override
    public String updateUser(Users farmer) {
        // Fetch the existing user
        Users existingUser = usersRepository.findById(farmer.getUser_id())
        .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Update other fields (if applicable)
        existingUser.setName(farmer.getName());
        existingUser.setEmail(farmer.getEmail());
        existingUser.setUpdatedAt(farmer.getUpdatedAt());

        // Update password only if changed
        if (farmer.getPassword() != null && !farmer.getPassword().isEmpty() &&
            !passwordEncoder.matches(farmer.getPassword(), existingUser.getPassword())) {
            existingUser.setPassword(passwordEncoder.encode(farmer.getPassword()));
        }

        // Save the updated user
        usersRepository.saveAndFlush(existingUser);

        return "User Successfully Updated";
    }

    @Override
    public String deleteUser(Long user_id) {
        usersRepository.deleteById(user_id);
        return "User with "+user_id+" Deleted Sucessfully";
    }

    @Override
    public Users getUser(Long user_id) {
        return usersRepository.findById(user_id).get();
    }

    @Override
    public List<Users> getUsers(String name) {
        return usersRepository.findByName(name);
    }

    @Override
    public List<Users> getAllUser() {
        return usersRepository.findAll();
    }

    @Override
    public Users findByEmail(String email) {
        return usersRepository.findByEmail(email);
    }

    @Override
    public Users findByPhone(String phone) {
        return usersRepository.findByPhone(phone).orElse(null);
    }
    
}
