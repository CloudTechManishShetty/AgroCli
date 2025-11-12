package com.AgroCli.AgroTech.service.iml;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.repository.FarmsRepository;
import com.AgroCli.AgroTech.repository.UsersRepository;
import com.AgroCli.AgroTech.service.FarmSpecification;
import com.AgroCli.AgroTech.service.UsersService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersServiceIml implements UsersService {

    @Autowired
    private final UsersRepository usersRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Autowired
    private FarmsRepository farmRepository;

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

    public List<Users> searchFarmers(String state, String district, String farmType) {
        
        // Step 1: Create the dynamic query for Farms
        Specification<Farms> spec = FarmSpecification.findByCriteria(state, district, farmType);
        
        // Step 2: Find all farms that match
        List<Farms> matchingFarms = farmRepository.findAll(spec);
        
        // Step 3: Get the unique IDs of the farmers who own these farms
        // Assuming your Farm model has a 'farmer_id' or 'user' field.
        // **Change 'getFarmerId()' to match your Farm model!**
        Set<Long> farmerIds = matchingFarms.stream()
                                   .map(farm -> farm.getFarmer().getUser_id())// <-- CRITICAL: Change this to match your Farm model
                                  .collect(Collectors.toSet());

        if (farmerIds.isEmpty()) {
            return List.of(); // Return an empty list if no farms matched
        }

        // Step 4: Find all Users (farmers) with those IDs
        return usersRepository.findAllById(farmerIds);
    }
    
}
