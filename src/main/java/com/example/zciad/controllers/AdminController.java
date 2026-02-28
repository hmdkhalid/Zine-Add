package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.repositories.MagasinRepository;
import com.example.zciad.dao.repositories.UserRepository;
import com.example.zciad.services.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
@RestController
@CrossOrigin(origins = {"http://localhost:4400","http://10.7.0.100:4400", "http://localhost:8085" })
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @PostMapping("/affecter")
    public ResponseEntity<Map<String, Object>> affecter(
            @RequestParam String superviseurId,
            @RequestParam String marchandiserId,
            @RequestBody List<String> magasinIds) {

        try {
            adminService.assignSuperviseurToMarchandiser(marchandiserId, superviseurId);
            adminService.assignMagasinsToMarchandiser(marchandiserId, magasinIds);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Affectation réussie !");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Erreur: " + e.getMessage());

            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @DeleteMapping("/supprimer-affectation")
    public ResponseEntity<String> supprimerAffectation(@RequestParam String marchandiserId) {
        adminService.removeAffectationFromMarchandiser(marchandiserId);
        return ResponseEntity.ok("Affectation supprimée !");
    }

    @GetMapping("/affectations")
    public ResponseEntity<List<Map<String, Object>>> getAllAffectations() {
        List<User> marchandiseurs = userRepository.findByRole("Marchandiser");
        List<Map<String, Object>> result = new ArrayList<>();

        for (User marchand : marchandiseurs) {
            Map<String, Object> map = new HashMap<>();
            User superviseur = null;
            if (marchand.getSuperviseurId() != null) {
                superviseur = userRepository.findById(marchand.getSuperviseurId()).orElse(null);
            }

            List<Magasin> magasins = new ArrayList<>();
            if (marchand.getMagasinIds() != null) {
                magasins = magasinRepository.findAllById(marchand.getMagasinIds());
            }

            map.put("id", marchand.getId());
            map.put("marchandiser", marchand);
            map.put("superviseur", superviseur);
            map.put("magasins", magasins);

            result.add(map);
        }

        return ResponseEntity.ok(result);
    }
}
