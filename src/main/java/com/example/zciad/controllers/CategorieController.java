package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Categorie;
import com.example.zciad.services.CategorieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085" })
public class CategorieController {

    private final CategorieService categorieService;

    @Autowired
    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @GetMapping
    public List<Categorie> getAllCategories() {
        return categorieService.getAll();
    }

    @PostMapping("/add")
    public Categorie addCategorie(@RequestBody Categorie categorie) {
        return categorieService.save(categorie);
    }

    @GetMapping("/{id}")
    public Optional<Categorie> getCategorieById(@PathVariable String id) {
        return categorieService.getById(id);
    }

    @PutMapping("/{id}")
    public Categorie updateCategorie(@PathVariable String id, @RequestBody Categorie categorie) {
        return categorieService.update(id, categorie);
    }

    @DeleteMapping("/{id}")
    public void deleteCategorie(@PathVariable String id) {
        categorieService.deleteById(id);
    }
}
