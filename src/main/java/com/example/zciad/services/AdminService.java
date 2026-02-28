package com.example.zciad.services;

import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    // Affecter un superviseur à un marchandiseur
    public void assignSuperviseurToMarchandiser(String marchandiserId, String superviseurId) {
        User marchandiser = userRepository.findById(marchandiserId).orElse(null);
        if (marchandiser != null) {
            marchandiser.setSuperviseurId(superviseurId);
            userRepository.save(marchandiser);
        }
    }

    // Affecter des magasins à un marchandiseur
    public void assignMagasinsToMarchandiser(String marchandiserId, List<String> magasinIds) {
        User marchandiser = userRepository.findById(marchandiserId).orElse(null);
        if (marchandiser != null) {
            marchandiser.setMagasinIds(magasinIds);
            userRepository.save(marchandiser);
        }
    }

    // Lister les marchandiseurs d’un superviseur
    public List<User> getMarchandiseursBySuperviseur(String superviseurId) {
        return userRepository.findByRoleAndSuperviseurId("MARCHANDISER", superviseurId);
    }// Supprimer l'affectation (superviseur + magasins)
    public void removeAffectationFromMarchandiser(String marchandiserId) {
        Optional<User> marchandiserOpt = userRepository.findById(marchandiserId);
        if (marchandiserOpt.isPresent()) {
            User marchandiser = marchandiserOpt.get();
            marchandiser.setSuperviseurId(null);
            marchandiser.setMagasinIds(null);
            userRepository.save(marchandiser);
        }
    }

    public long getTotalAffectations() {
        List<User> marchandiseurs = userRepository.findByRole("Marchandiser");
        return marchandiseurs.stream()
                .filter(u -> u.getSuperviseurId() != null || (u.getMagasinIds() != null && !u.getMagasinIds().isEmpty()))
                .count();
    }


}
