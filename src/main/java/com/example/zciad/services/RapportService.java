package com.example.zciad.services;

import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.repositories.UserRepository;
import com.example.zciad.dao.repositories.MagasinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RapportService {

    @Autowired
    private MagasinRepository magasinRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Map<String, Object>> getMarchandiseursAvecMagasins(String superviseurId) {
        List<User> marchandiseurs = userRepository.findByRoleAndSuperviseurId("marchandiseur", superviseurId);
        List<Magasin> tousLesMagasins = magasinRepository.findBySuperviseurId(superviseurId);

        List<Map<String, Object>> result = new ArrayList<>();

        for (User user : marchandiseurs) {
            // ✅ Création de l'objet marchandiseur
            Map<String, Object> marchandiseurObj = new HashMap<>();
            marchandiseurObj.put("id", user.getId());
            marchandiseurObj.put("username", user.getUsername());

            // ✅ Création de la liste des magasins
            List<Map<String, Object>> magasinsList = new ArrayList<>();
            for (Magasin m : tousLesMagasins) {
                if (m.getUserId() != null && m.getUserId().equals(user.getId())) {
                    Map<String, Object> mag = new HashMap<>();
                    mag.put("id", m.getId());
                    mag.put("name", m.getName());
                    magasinsList.add(mag);
                }
            }

            // ✅ Structure finale correcte
            Map<String, Object> item = new HashMap<>();
            item.put("marchandiseur", marchandiseurObj);  // Objet marchandiseur
            item.put("magasins", magasinsList);           // Liste des magasins

            result.add(item);
        }

        return result;
    }
}