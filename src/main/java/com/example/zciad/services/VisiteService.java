package com.example.zciad.services;

import com.example.zciad.dao.entities.Visite;
import com.example.zciad.dao.repositories.VisiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class VisiteService {

    @Autowired
    private VisiteRepository visiteRepository;

    // ✅ Sauvegarder une visite complète
    public Visite saveVisite(Visite visite) {
        return visiteRepository.save(visite);
    }

    // ✅ Démarrer une visite avec une date automatique
    public Visite startVisite(String userId, String magasinNom) {
        Visite visite = new Visite();
        visite.setId(UUID.randomUUID().toString());
        visite.setUserId(userId);
        visite.setMagasinNom(magasinNom);
        visite.setStartDate(new Date());
        visite.setDetectionIds(new ArrayList<>());
        visite.setInnovationIds(new ArrayList<>());
        return visiteRepository.save(visite);
    }

    // ✅ Terminer une visite en ajoutant la date de fin
    public Visite endVisite(String id, Date endDate) {
        Optional<Visite> optional = visiteRepository.findById(id);
        if (optional.isPresent()) {
            Visite visite = optional.get();
            visite.setEndDate(endDate);
            return visiteRepository.save(visite);
        } else {
            throw new RuntimeException("Visite introuvable avec l'id : " + id);
        }
    }

    // ✅ Ajouter une détection à la visite
    public Visite addDetectionToVisite(String visiteId, String detectionId) {
        Visite visite = visiteRepository.findById(visiteId)
                .orElseThrow(() -> new RuntimeException("Visite non trouvée : " + visiteId));
        List<String> list = visite.getDetectionIds();
        if (!list.contains(detectionId)) {
            list.add(detectionId);
            visite.setDetectionIds(list);
            visiteRepository.save(visite);
        }
        return visite;
    }

    // ✅ Ajouter une innovation à la visite
    public Visite addInnovationToVisite(String visiteId, String innovationId) {
        Visite visite = visiteRepository.findById(visiteId)
                .orElseThrow(() -> new RuntimeException("Visite non trouvée : " + visiteId));
        List<String> list = visite.getInnovationIds();
        if (!list.contains(innovationId)) {
            list.add(innovationId);
            visite.setInnovationIds(list);
            visiteRepository.save(visite);
        }
        return visite;
    }

    public List<Visite> getByUserAndMagasin(String userId, String magasinNom) {
        return visiteRepository.findByUserIdAndMagasinNom(userId, magasinNom);
    }


    // ✅ Obtenir les visites d’un utilisateur
    public List<Visite> getVisitesByUser(String userId) {
        return visiteRepository.findByUserId(userId);
    }

    // ✅ Obtenir toutes les visites
    public List<Visite> getAllVisites() {
        return visiteRepository.findAll();
    }
}

