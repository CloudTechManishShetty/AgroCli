package com.AgroCli.AgroTech.controller;

import com.AgroCli.AgroTech.model.Annoncements;
import com.AgroCli.AgroTech.service.AnnoncementsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/announcements")
public class AnnoncementController {

	@Autowired
	private AnnoncementsService annoncementsService;

	@PostMapping
	public ResponseEntity<Annoncements> addAnnouncement(@RequestBody Annoncements annoncement) {
		Annoncements saved = annoncementsService.addAnnoncement(annoncement);
		return ResponseEntity.ok(saved);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> updateAnnouncement(@PathVariable("id") Long id, @RequestBody Annoncements annoncement) {
		annoncement.setAnnouncement_id(id);
		String result = annoncementsService.updateAnnoncement(annoncement);
		return ResponseEntity.ok(result);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteAnnouncement(@PathVariable("id") Long id) {
		Annoncements annoncement = annoncementsService.getAnnoncementById(id);
		String result = annoncementsService.deleteAnnoncement(annoncement);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Annoncements> getAnnouncementById(@PathVariable("id") Long id) {
		Annoncements annoncement = annoncementsService.getAnnoncementById(id);
		return ResponseEntity.ok(annoncement);
	}

	@GetMapping
	public ResponseEntity<List<Annoncements>> listAllAnnouncements() {
		return ResponseEntity.ok(annoncementsService.listAllAnnoncements());
	}

	@GetMapping("/search")
	public ResponseEntity<List<Annoncements>> searchAnnouncements(@RequestParam String type) {
		return ResponseEntity.ok(annoncementsService.searchAnnoncements(type));
	}
}

