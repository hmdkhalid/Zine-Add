package com.example.zciad.services;

import com.example.zciad.dao.entities.Categorie;
import com.example.zciad.dao.repositories.CategorieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategorieService {

    @Autowired
    private CategorieRepository categorieRepository;

    public Categorie save(Categorie categorie) {
        return categorieRepository.save(categorie);
    }

    public List<Categorie> getAll() {
        return categorieRepository.findAll();
    }

    public Optional<Categorie> getById(String id) {
        return categorieRepository.findById(id);
    }

    public void deleteById(String id) {
        categorieRepository.deleteById(id);
    }

    public Categorie update(String id, Categorie updated) {
        Optional<Categorie> existing = getById(id);
        if (existing.isPresent()) {
            updated.setId(id);
            return categorieRepository.save(updated);  // ✅ correction ici
        }
        return null;
    }
    public long getTotalCategories() {
        return categorieRepository.count();
    }

}
