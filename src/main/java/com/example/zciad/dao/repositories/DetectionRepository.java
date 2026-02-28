package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Detection;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DetectionRepository extends MongoRepository<Detection, String> {

    // Recherche par nom du produit (insensible à la casse)
    List<Detection> findByProductNameContainingIgnoreCase(String name);

    // Recherche par utilisateur
    List<Detection> findByUserId(String userId);

    // Recherche par identifiant de visite
    List<Detection> findByVisitId(String visitId);
    List<Detection> findByUserIdAndMagasinId(String userId, String magasinId);


}
