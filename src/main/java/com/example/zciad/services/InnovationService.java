package com.example.zciad.services;

import com.example.zciad.dao.entities.Innovation;
import com.example.zciad.dao.entities.ProduitInnovation;
import com.example.zciad.dao.entities.StockEntry;
import com.example.zciad.dao.repositories.InnovationRepository;
import com.example.zciad.dao.repositories.VisiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InnovationService {

    @Autowired
    private InnovationRepository repo;

    @Autowired
    private VisiteRepository visiteRepository;

    // ✅ Enregistrer une innovation manuellement
    public Innovation save(Innovation i) {
        return repo.save(i);
    }

    // ✅ Obtenir toutes les innovations
    public List<Innovation> getAll() {
        return repo.findAll();
    }

    // ✅ Obtenir toutes les innovations d'un utilisateur
    public List<Innovation> getByUserId(String userId) {
        return repo.findByUserId(userId);
    }

    // ✅ Démarrer un inventaire (sans produits au départ)
    public Innovation startInventory(String userId, String magasinNom, LocalDateTime startDate) {
        Innovation innovation = Innovation.builder()
                .userId(userId)
                .magasinId(magasinNom)
                .startDate(startDate)
                .produits(new ArrayList<>()) // Important pour éviter les NullPointerException
                .build();

        return repo.save(innovation);
    }

    // ✅ Démarrer un inventaire avec liaison à une visite
    public Innovation startInventory(String userId, String magasinNom, LocalDateTime startDate, String visitId) {
        Innovation innovation = new Innovation();
        innovation.setUserId(userId);
        innovation.setMagasinNom(magasinNom); // ✅ CORRECTION: utiliser magasinNom au lieu de magasinId
        innovation.setStartDate(startDate);
        innovation.setVisitId(visitId);
        innovation.setProduits(new ArrayList<>()); // ✅ IMPORTANT: initialiser la liste des produits

        Innovation savedInnovation = repo.save(innovation);

        // 🔁 maintenant, on ajoute son ID à la Visite concernée
        visiteRepository.findById(visitId).ifPresent(visite -> {
            if (visite.getInnovationIds() == null) {
                visite.setInnovationIds(new ArrayList<>());
            }
            visite.getInnovationIds().add(savedInnovation.getId());
            visiteRepository.save(visite);
        });

        return savedInnovation;
    }

    // ✅ Terminer un inventaire
    public Innovation endInventory(String userId, String magasinNom, LocalDateTime endDate) {
        Innovation innovation = repo.findFirstByUserIdAndMagasinIdAndEndDateIsNullOrderByStartDateDesc(userId, magasinNom);
        if (innovation != null) {
            innovation.setEndDate(endDate);
            return repo.save(innovation);
        }
        throw new RuntimeException("Aucune innovation en cours trouvée.");
    }

    // ✅ Ajouter un produit à une innovation
    public Innovation addProductToInnovation(String innovationId, Map<String, Object> productData) {
        Innovation innovation = repo.findById(innovationId)
                .orElseThrow(() -> new RuntimeException("Innovation non trouvée : " + innovationId));

        ProduitInnovation produit = new ProduitInnovation();
        produit.setNom((String) productData.get("nom"));
        produit.setImageBase64((String) productData.get("imageBase64"));

        List<Map<String, Object>> stockList = (List<Map<String, Object>>) productData.get("stocks");

        List<StockEntry> stockEntries = stockList.stream().map(stock -> {
            int stockQty = (int) stock.get("stock");
            String dateStr = (String) stock.get("expirationDate");
            LocalDateTime expiration = LocalDateTime.parse(dateStr);
            return new StockEntry(stockQty, expiration, innovationId);

        }).toList();

        produit.setStocks(stockEntries);

        if (innovation.getProduits() == null) {
            innovation.setProduits(new ArrayList<>());
        }

        innovation.getProduits().add(produit);
        return repo.save(innovation);
    }

    // ✅ Ajouter du stock à un produit existant dans une innovation
    public Innovation addStockToInnovation(String innovationId, String productName, int stock, LocalDateTime expirationDate) {
        Innovation innovation = repo.findById(innovationId)
                .orElseThrow(() -> new RuntimeException("Innovation non trouvée avec l'id: " + innovationId));

        for (ProduitInnovation produit : innovation.getProduits()) {
            if (produit.getNom().equals(productName)) {
                produit.getStocks().add(new StockEntry(stock, expirationDate, innovationId));
                return repo.save(innovation);
            }
        }

        throw new RuntimeException("Produit introuvable dans l'innovation.");
    }

    // ✅ CORRECTION MAJEURE: Méthode pour récupérer les produits avec nom et image
    public List<Map<String, String>> getProduitsNomEtImageByInnovationIds(List<String> innovationIds) {
        List<Map<String, String>> result = new ArrayList<>();

        System.out.println("🔍 Recherche produits pour " + innovationIds.size() + " innovations");

        for (String innovationId : innovationIds) {
            System.out.println("🔍 Traitement innovation ID: " + innovationId);

            Innovation innovation = repo.findById(innovationId).orElse(null);

            if (innovation == null) {
                System.out.println("❌ Innovation non trouvée: " + innovationId);
                continue;
            }

            System.out.println("✅ Innovation trouvée: " + innovationId);

            // ✅ CORRECTION: Vérifier si la liste des produits existe et n'est pas vide
            if (innovation.getProduits() == null || innovation.getProduits().isEmpty()) {
                System.out.println("❌ Aucun produit dans cette innovation");
                continue;
            }

            System.out.println("✅ Nombre de produits: " + innovation.getProduits().size());

            for (ProduitInnovation produit : innovation.getProduits()) {
                Map<String, String> produitMap = new HashMap<>();

                String nom = produit.getNom();
                String imageBase64 = produit.getImageBase64();

                System.out.println("   - Produit nom: '" + nom + "'");
                System.out.println("   - Image présente: " + (imageBase64 != null && !imageBase64.isEmpty()));

                // ✅ CORRECTION: S'assurer que les valeurs ne sont jamais null
                produitMap.put("nom", nom != null ? nom : "Produit sans nom");
                produitMap.put("imageBase64", imageBase64 != null ? imageBase64 : "");

                result.add(produitMap);
            }
        }

        System.out.println("🔍 Total produits retournés: " + result.size());
        return result;
    }

    // ✅ Méthode alternative pour récupérer seulement les noms
    public List<String> getNomsProduitsByInnovationIds(List<String> innovationIds) {
        List<String> nomsProduits = new ArrayList<>();

        for (String id : innovationIds) {
            Innovation innovation = repo.findById(id).orElse(null);
            if (innovation != null && innovation.getProduits() != null) {
                for (ProduitInnovation produit : innovation.getProduits()) {
                    if (produit.getNom() != null && !produit.getNom().isEmpty()) {
                        nomsProduits.add(produit.getNom());
                    }
                }
            }
        }

        return nomsProduits;
    }
}