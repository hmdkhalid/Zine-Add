package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Detection;
import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.repositories.DetectionRepository;
import com.example.zciad.services.RapportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rapport")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
public class RapportController {

    @Autowired
    private RapportService rapportService;

    @Autowired
    private DetectionRepository detectionRepository; // ✅ Injecté correctement

    @GetMapping("/marchandiseurs-avec-magasins/{superviseurId}")
    public List<Map<String, Object>> getMarchandiseursAvecMagasins(@PathVariable String superviseurId) {
        return rapportService.getMarchandiseursAvecMagasins(superviseurId);
    }


    @GetMapping("/detections/by-user-and-magasin")
    public List<Detection> getDetectionsByUserAndMagasin(
            @RequestParam String userId,
            @RequestParam String magasinId) {
        return detectionRepository.findByUserIdAndMagasinId(userId, magasinId);
    }
}
