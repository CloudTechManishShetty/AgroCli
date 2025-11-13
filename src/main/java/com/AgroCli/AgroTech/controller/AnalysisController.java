package com.AgroCli.AgroTech.controller;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.AgroCli.AgroTech.dto.ChartDataResponse;
import com.AgroCli.AgroTech.dto.PythonRequest;
import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.repository.FarmsRepository;
import com.AgroCli.AgroTech.repository.UsersRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;


import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/analysis")
@CrossOrigin(origins = "https://agrotech-y6s1.onrender.com")
public class AnalysisController {

    private final FarmsRepository farmsRepository;
    private final UsersRepository usersRepository;
    private final WebClient pythonServiceClient;

    public AnalysisController(FarmsRepository farmsRepository, 
                              UsersRepository usersRepository, 
                              WebClient pythonServiceClient) {
        this.farmsRepository = farmsRepository;
        this.usersRepository = usersRepository;
        this.pythonServiceClient = pythonServiceClient;
    }

    @GetMapping("/crop-suitability")
    public ResponseEntity<ChartDataResponse> getCropSuitability(Principal principal) {
        // 1. Get the current user
        Users currentUser = usersRepository.findByPhone(principal.getName()) // Assuming phone is the username
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // 2. Get all of the user's farm locations
        List<Farms> userFarms = farmsRepository.findByFarmer(currentUser);
        List<String> locations = userFarms.stream()
                .map(farm -> farm.getVillage() + ", " + farm.getDistrict())
                .distinct()
                .collect(Collectors.toList());

        // 3. Define the crops you want to analyze
        List<String> cropsToAnalyze = List.of("Rice", "Wheat", "Sugarcane", "Cotton");

        // 4. Create the request for the Python service
        PythonRequest request = new PythonRequest(locations, cropsToAnalyze);

        System.out.println("AnalysisController: Attempting to call Python service at http://localhost:8000/generate-chart-data");

        try {
                // 2. Make the call and "block" (wait) for the response
                String pythonResponse = pythonServiceClient.post()
                        .uri("/generate-chart-data")
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .bodyValue(request)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(); // <-- This is the key change
                System.out.println("AnalysisController: Received response from Python service: " + pythonResponse);
                
                // 3. Manually parse the JSON (since we are not in a .flatMap)
                ObjectMapper mapper = new ObjectMapper();
                ChartDataResponse chartData = mapper.readValue(pythonResponse, ChartDataResponse.class);

                // 4. Return the successful response
                return ResponseEntity.ok(chartData);

        } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                return ResponseEntity.status(500).build();
        }
    }
    
}