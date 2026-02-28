package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Magasin;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MagasinRepository extends MongoRepository<Magasin, String> {
    Magasin findByName(String name);
    // Vous pouvez ajouter des méthodes de recherche personnalisées si nécessaire
    List<Magasin> findBySuperviseurId(String superviseurId);

}