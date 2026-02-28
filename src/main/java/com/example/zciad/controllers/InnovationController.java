package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Innovation;
import com.example.zciad.dao.repositories.InnovationRepository;
import com.example.zciad.services.InnovationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/innovations")
@CrossOrigin(origins = {"http://localhost:4300", "http://localhost:8085"})
public class InnovationController {

    @Autowired
    private InnovationService innovationService;

    @Autowired
    private InnovationRepository innovationRepository;

    // ✅ Enregistrement simple d'une innovation
    @PostMapping
    public Innovation save(@RequestBody Innovation innovation) {
        return innovationRepository.save(innovation);
    }

    // ✅ Récupérer toutes les innovations
    @GetMapping
    public List<Innovation> getAll() {
        return innovationService.getAll();
    }

    // ✅ Récupérer les innovations d’un utilisateur
    @GetMapping("/user/{userId}")
    public List<Innovation> getByUser(@PathVariable String userId) {
        return innovationService.getByUserId(userId);
    }

    // ✅ Démarrer un inventaire
    @PostMapping("/start-inventory")
    public ResponseEntity<Innovation> startInventory(@RequestBody Map<String, Object> payload) {
        String userId = (String) payload.get("userId");
        String magasinNom = (String) payload.get("magasinNom");
        String visitId = (String) payload.get("visitId");
        LocalDateTime startDate = LocalDateTime.parse((String) payload.get("startDate"));

        Innovation innovation = innovationService.startInventory(userId, magasinNom, startDate, visitId);
        return ResponseEntity.ok(innovation);
    }

    // ✅ Terminer un inventaire avec PUT /end/{id}
    @PutMapping("/end/{id}")
    public ResponseEntity<?> endInventoryById(@PathVariable String id) {
        return innovationRepository.findById(id)
                .map(innovation -> {
                    innovation.setEndDate(LocalDateTime.now());
                    innovationRepository.save(innovation);
                    return ResponseEntity.ok("Inventaire terminé !");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ (Alternative) Terminer avec données explicites (optionnel)
    @PostMapping("/end-inventory")
    public Innovation endInventory(@RequestBody Map<String, Object> data) {
        String userId = (String) data.get("userId");
        String magasinNom = (String) data.get("magasinNom");
        LocalDateTime endDate = LocalDateTime.parse((String) data.get("endDate"));

        return innovationService.endInventory(userId, magasinNom, endDate);
    }

    // ✅ Ajouter un produit à une innovation
    @PostMapping("/{id}/add-product")
    public Innovation addProductToInnovation(
            @PathVariable String id,
            @RequestBody Map<String, Object> productData) {

        return innovationService.addProductToInnovation(id, productData);
    }

    // ✅ Ajouter un stock à un produit
    @PostMapping("/{id}/add-stock")
    public Innovation addStockToInnovation(
            @PathVariable String id,
            @RequestBody Map<String, Object> stockData) {

        String productName = (String) stockData.get("productName");
        Integer stock = (Integer) stockData.get("stock");
        String expirationDateStr = (String) stockData.get("expirationDate");
        LocalDateTime expirationDate = LocalDateTime.parse(expirationDateStr);

        return innovationService.addStockToInnovation(id, productName, stock, expirationDate);
    }

    // ✅ Récupérer les produits d'une innovation
    @GetMapping("/{id}/products")
    public List<Map<String, Object>> getProductsByInnovationId(@PathVariable String id) {
        Innovation innovation = innovationRepository.findById(id).orElse(null);
        if (innovation == null) {
            throw new RuntimeException("Innovation non trouvée pour l'id : " + id);
        }

        return innovation.getProduits().stream().map(prod -> {
            // Filtrer les stocks liés à CETTE innovation
            var stocksPourCetteInnovation = prod.getStocks().stream()
                    .filter(s -> id.equals(s.getInnovationId()))
                    .toList();

            return Map.of(
                    "nom", prod.getNom(),
                    "stocks", stocksPourCetteInnovation,
                    "image", prod.getImageBase64() != null ? prod.getImageBase64() : ""
            );
        }).toList();
    }
}
