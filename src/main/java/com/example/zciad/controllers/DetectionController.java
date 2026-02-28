package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Detection;
import com.example.zciad.services.DetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/detections")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
public class DetectionController {

    @Autowired
    private DetectionService detectionService;

    // ✅ Enregistrer une détection (avec date auto)
    @PostMapping
    public Detection saveDetection(@RequestBody Detection detection) {
        detection.setDetectedAt(new Date());
        return detectionService.saveDetection(detection);
    }

    // ✅ Récupérer toutes les détections
    @GetMapping
    public List<Detection> getAllDetections() {
        return detectionService.getAllDetections();
    }

    // ✅ Recherche par nom du produit
    @GetMapping("/search")
    public List<Detection> searchByProductName(@RequestParam String name) {
        return detectionService.searchByProductName(name);
    }

    // ✅ Modifier une détection
    @PutMapping("/{id}")
    public Detection updateDetection(@PathVariable String id, @RequestBody Detection detection) {
        detection.setId(id);
        return detectionService.updateDetection(detection);
    }

    // ✅ Supprimer une détection
    @DeleteMapping("/{id}")
    public void deleteDetection(@PathVariable String id) {
        detectionService.deleteDetection(id);
    }

    // ✅ Obtenir les détections par utilisateur
    @GetMapping("/user/{userId}")
    public List<Detection> getByUser(@PathVariable String userId) {
        return detectionService.getByUserId(userId);
    }

    // ✅ Obtenir les détections par ID de visite
    @GetMapping("/visit/{visitId}")
    public List<Detection> getByVisit(@PathVariable String visitId) {
        return detectionService.getByVisitId(visitId);
    }

    // ✅ Obtenir les détections avec leurs stocks associés
    @GetMapping("/with-stock")
    public List<Map<String, Object>> getDetectionsWithStock() {
        return detectionService.getDetectionsWithStock();
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getDetectionById(@PathVariable String id) {
        Detection detection = detectionService.getById(id);
        if (detection != null) {
            return ResponseEntity.ok(detection);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Détection non trouvée"));
        }
    }

    @GetMapping("/by-user-and-magasin")
    public List<Detection> getByUserAndMagasin(
            @RequestParam String userId,
            @RequestParam String magasinId) {

        System.out.println("🔍 Recherche détection pour userId=" + userId + " et magasinId=" + magasinId);
        return detectionService.getByUserIdAndMagasinId(userId, magasinId);
    }






}
