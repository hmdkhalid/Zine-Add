package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Visite;
import com.example.zciad.services.InnovationService;
import com.example.zciad.services.VisiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/visites")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085","http://10.7.0.100:4400"})
public class VisiteController {

    @Autowired
    private VisiteService visiteService;

    @Autowired
    private InnovationService innovationService;

    // ✅ Sauvegarder une visite complète
    @PostMapping
    public Visite saveVisite(@RequestBody Visite visite) {
        return visiteService.saveVisite(visite);
    }

    // ✅ Démarrer une visite
    @PostMapping("/start")
    public Visite startVisite(@RequestParam String userId, @RequestParam String magasinNom) {
        return visiteService.startVisite(userId, magasinNom);
    }

    // ✅ Terminer une visite avec une date (optionnelle)
    @PutMapping("/{id}/end")
    public Visite endVisite(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Date endDate = new Date(); // maintenant

        if (body.containsKey("endDate")) {
            try {
                String dateStr = body.get("endDate").toString();
                LocalDateTime localDateTime = LocalDateTime.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                endDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException e) {
                throw new RuntimeException("Format de date invalide : " + e.getMessage());
            }
        }

        return visiteService.endVisite(id, endDate);
    }

    // ✅ Ajouter une détection à une visite
    @PutMapping("/add-detection")
    public Visite addDetection(@RequestParam String visiteId, @RequestParam String detectionId) {
        return visiteService.addDetectionToVisite(visiteId, detectionId);
    }

    // ✅ Ajouter une innovation à une visite
    @PutMapping("/add-innovation")
    public Visite addInnovation(@RequestParam String visiteId, @RequestParam String innovationId) {
        return visiteService.addInnovationToVisite(visiteId, innovationId);
    }

    // ✅ Récupérer les visites d'un utilisateur
    @GetMapping("/user/{userId}")
    public List<Visite> getByUser(@PathVariable String userId) {
        return visiteService.getVisitesByUser(userId);
    }

    // ✅ Récupérer toutes les visites
    @GetMapping
    public List<Visite> getAll() {
        return visiteService.getAllVisites();
    }

    // ✅ CORRECTION MAJEURE: Endpoint pour récupérer les visites avec produits
    @GetMapping(value = "/by-user-and-magasin", produces = "application/json")
    public List<Map<String, Object>> getVisitesByUserAndMagasin(
            @RequestParam String userId,
            @RequestParam String magasinNom) {

        List<Visite> visites = visiteService.getByUserAndMagasin(userId, magasinNom);

        System.out.println("🔍 Nombre de visites trouvées: " + visites.size());

        // ✅ Formatter propre pour Flutter : ISO-like
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");

        return visites.stream().map(visite -> {
            Map<String, Object> map = new HashMap<>();


            // ✅ Format de date propre
            if (visite.getStartDate() != null) {
                map.put("startDate", formatter.format(visite.getStartDate())); // ex: 2025-05-23T13:27:43
            } else {
                map.put("startDate", "");
            }

            if (visite.getEndDate() != null) {
                map.put("endDate", formatter.format(visite.getEndDate()));
            } else {
                map.put("endDate", null);
            }

            // ✅ Gestion des innovations
            List<String> innovationIds = visite.getInnovationIds();
            if (innovationIds == null) {
                innovationIds = new ArrayList<>();
            }

            System.out.println("🔍 Innovation IDs pour la visite " + visite.getId() + ": " + innovationIds);

            map.put("innovationCount", innovationIds.size());

            // ✅ Récupérer produits associés aux innovations
            List<Map<String, String>> produits = new ArrayList<>();
            if (!innovationIds.isEmpty()) {
                produits = innovationService.getProduitsNomEtImageByInnovationIds(innovationIds);
                System.out.println("🔍 Produits récupérés: " + produits.size());

                for (int i = 0; i < produits.size(); i++) {
                    Map<String, String> produit = produits.get(i);
                    System.out.println("   [" + i + "] - Nom: '" + produit.get("nom") + "'");
                    System.out.println("   [" + i + "] - Image présente: " + (produit.get("imageBase64") != null && !produit.get("imageBase64").isEmpty()));
                }
            } else {
                System.out.println("❌ Aucun innovation ID trouvé pour cette visite");
            }

            map.put("products", produits);

            return map;
        }).collect(Collectors.toList());
    }
}