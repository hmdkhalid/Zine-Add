package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Produit;
import com.example.zciad.services.ProduitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/produits")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
public class ProduitController {

    @Autowired
    private ProduitService produitService;

    // ✅ Récupérer tous les produits
    @GetMapping
    public List<Produit> getAllProduits() {
        return produitService.getAll();
    }

    // ✅ Ajouter un nouveau produit
    @PostMapping("/add")
    public Produit addProduit(@RequestBody Produit produit) {
        return produitService.save(produit);
    }

    // ✅ Récupérer un produit par son ID
    @GetMapping("/{id}")
    public Optional<Produit> getProduit(@PathVariable String id) {
        return produitService.getById(id);
    }

    // ✅ Modifier un produit
    @PutMapping("/{id}")
    public Produit updateProduit(@PathVariable String id, @RequestBody Produit produit) {
        return produitService.update(id, produit);
    }

    // ✅ Supprimer un produit
    @DeleteMapping("/{id}")
    public void deleteProduit(@PathVariable String id) {
        produitService.deleteById(id);
    }

    // ✅ Récupérer tous les produits d'une catégorie
    @GetMapping("/by-categorie/{categorieId}")
    public List<Produit> getByCategorie(@PathVariable String categorieId) {
        return produitService.getByCategorieId(categorieId);
    }

    // ✅ [Optionnel] Recherche de produit par nom (ex: /search?nom=produit1)
    @GetMapping("/search")
    public List<Produit> searchByNom(@RequestParam("nom") String nom) {
        return produitService.searchByNom(nom);
    }
    // ✅ Récupérer les produits groupés par catégorie
    @GetMapping("/grouped-by-categorie")
    public List<Map<String, Object>> getProduitsGroupedByCategorie() {
        return produitService.getProduitsGroupedByCategorie();
    }

}
