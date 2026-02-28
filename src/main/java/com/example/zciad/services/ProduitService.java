// ProduitService.java
package com.example.zciad.services;

import com.example.zciad.dao.entities.Categorie;
import com.example.zciad.dao.entities.Produit;
import com.example.zciad.dao.repositories.CategorieRepository;
import com.example.zciad.dao.repositories.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
public class ProduitService {
    @Autowired
    private CategorieRepository categorieRepository;


    @Autowired
    private ProduitRepository produitRepository;

    public Produit save(Produit produit) {
        return produitRepository.save(produit);
    }

    public List<Produit> getAll() {
        return produitRepository.findAll();
    }

    public Optional<Produit> getById(String id) {
        return produitRepository.findById(id);
    }

    public void deleteById(String id) {
        produitRepository.deleteById(id);
    }

    public Produit update(String id, Produit updated) {
        return produitRepository.findById(id).map(p -> {
            updated.setId(id);
            return produitRepository.save(updated);
        }).orElse(null);
    }

    public List<Produit> getByCategorieId(String categorieId) {
        return produitRepository.findByCategorieId(categorieId);
    }
    public List<Produit> searchByNom(String nom) {
        return produitRepository.findByNomContainingIgnoreCase(nom);
    }
    public List<Map<String, Object>> getProduitsGroupedByCategorie() {
        List<Produit> produits = produitRepository.findAll();
        List<Categorie> categories = categorieRepository.findAll();

        // Créer un map rapide des ID ➝ nom
        Map<String, String> categorieNomMap = new HashMap<>();
        for (Categorie c : categories) {
            categorieNomMap.put(c.getId(), c.getNom());
        }

        // Grouper les produits par nom de catégorie
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();

        for (Produit p : produits) {
            String catNom = categorieNomMap.getOrDefault(p.getCategorieId(), "Inconnue");

            grouped.computeIfAbsent(catNom, k -> new ArrayList<>()).add(
                    Map.of("nom", p.getNom()) // tu peux ajouter plus de champs ici si tu veux
            );
        }

        // Convertir pour l'envoi au frontend
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : grouped.entrySet()) {
            result.add(Map.of(
                    "categorie", entry.getKey(),
                    "produits", entry.getValue()
            ));
        }

        return result;
    }


}