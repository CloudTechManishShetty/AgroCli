package com.AgroCli.AgroTech.controller;

import com.AgroCli.AgroTech.model.Farms;
import com.AgroCli.AgroTech.model.Users;
import com.AgroCli.AgroTech.repository.UsersRepository;
import com.AgroCli.AgroTech.service.FarmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/farms")
public class FarmsController {

	@Autowired
	private FarmsService farmsService;
	private final UsersRepository usersRepository;

    // 1. Using Constructor Injection (Best Practice)
    public FarmsController(FarmsService farmsService, UsersRepository usersRepository) {
        this.farmsService = farmsService;
        this.usersRepository = usersRepository;
    }

	@PostMapping
	public ResponseEntity<Farms> addFarm(@RequestBody Farms farm, Principal principal) {
		// 1. Get the username of the currently logged-in user from the security context
		String username = principal.getName();
		System.out.println("Current logged-in user: " + username);

		// 2. Fetch the full User/Farmer entity from your database
		Users currentUser = usersRepository.findByPhone(username)
				.orElseThrow(() -> new RuntimeException("Current user not found in database"));
		System.out.println("Fetched user from DB: " + currentUser);
		
		// 3. THIS IS THE CRITICAL FIX: Set the fetched user on the new farm object
		farm.setFarmer(currentUser); 
		
		// 4. Now, save the farm. It will have the correct farmer_id.
		Farms savedFarm = farmsService.addfarmf(farm); // Assuming farmService handles the save
		return new ResponseEntity<>(savedFarm, HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> updateFarm(@PathVariable("id") Long farmId, @RequestBody Farms farm) {
		farm.setFarm_id(farmId);
		String result = farmsService.updatefarm(farmId,farm);
		return ResponseEntity.ok(result);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteFarm(@PathVariable("id") Long farmId) {
		String result = farmsService.deletefarm(farmId);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Farms> getFarmById(@PathVariable("id") Long farmId) {
		Farms farm = farmsService.getfarmId(farmId);
		return ResponseEntity.ok(farm);
	}

	@GetMapping
	public ResponseEntity<List<Farms>> listAllFarms() {
		return ResponseEntity.ok(farmsService.listAllfarms());
	}

	@GetMapping("/by-farmer")
	public ResponseEntity<List<Farms>> getFarmsByFarmer(Principal principal) {
		String username = principal.getName();
		Users currentUser = usersRepository.findByPhone(username)
				.orElseThrow(() -> new RuntimeException("Current user not found in database"));
		List<Farms> farms = farmsService.getFarmsByFarmer(currentUser);
		return ResponseEntity.ok(farms);
	}

	@GetMapping("/search")
	public ResponseEntity<List<Farms>> searchFarms(
			@RequestParam(required = false) String cropType,
			@RequestParam(required = false) String village,
			@RequestParam(required = false) String district,
			@RequestParam(required = false) String state) {
		return ResponseEntity.ok(farmsService.searchfarms(cropType, village, district, state));
	}

	@GetMapping("/search/crop")
	public ResponseEntity<List<Farms>> searchFarmsByCrop(@RequestParam String cropType) {
		return ResponseEntity.ok(farmsService.searchfarmsc(cropType));
	}

	@GetMapping("/search/village")
	public ResponseEntity<List<Farms>> searchFarmsByVillage(@RequestParam String village) {
		return ResponseEntity.ok(farmsService.searchfarmsv(village));
	}

	@GetMapping("/search/district")
	public ResponseEntity<List<Farms>> searchFarmsByDistrict(@RequestParam String district) {
		return ResponseEntity.ok(farmsService.searchfarmsd(district));
	}

	@GetMapping("/search/state")
	public ResponseEntity<List<Farms>> searchFarmsByState(@RequestParam String state) {
		return ResponseEntity.ok(farmsService.searchfarms(state));
	}
}

