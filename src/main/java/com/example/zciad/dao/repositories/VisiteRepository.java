package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Visite;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VisiteRepository extends MongoRepository<Visite, String> {
    List<Visite> findByUserId(String userId);
    List<Visite> findByUserIdAndMagasinNom(String userId, String magasinNom);

}
