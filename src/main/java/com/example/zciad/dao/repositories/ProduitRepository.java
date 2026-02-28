// ProduitRepository.java
package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Produit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProduitRepository extends MongoRepository<Produit, String> {
    List<Produit> findByCategorieId(String categorieId);
    List<Produit> findByNomContainingIgnoreCase(String nom);


}
