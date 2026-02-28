package com.example.zciad.services;


import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.repositories.MagasinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MagasinService {

    private final MagasinRepository magasinRepository;

    @Autowired
    public MagasinService(MagasinRepository magasinRepository) {
        this.magasinRepository = magasinRepository;
    }

    // Récupérer tous les magasins
    public List<Magasin> getAllMagasins() {
        return magasinRepository.findAll();
    }

    // Ajouter un magasin
    public Magasin addMagasin(Magasin magasin) {
        return magasinRepository.save(magasin);
    }

    // Trouver un magasin par ID
    public Optional<Magasin> getMagasinById(String id) {
        return magasinRepository.findById(id);
    }

    // Supprimer un magasin
    public void deleteMagasin(String id) {
        magasinRepository.deleteById(id);
    }

    // Mettre à jour un magasin
    public Magasin updateMagasin(String id, Magasin magasin) {
        if (magasinRepository.existsById(id)) {
            magasin.setId(id);
            return magasinRepository.save(magasin);
        }
        return null;
    }
    public long getTotalMagasins() {
        return magasinRepository.count(); // Si tu utilises un repository
    }


}