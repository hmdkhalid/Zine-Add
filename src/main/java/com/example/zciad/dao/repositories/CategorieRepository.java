// CategorieRepository.java
package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Categorie;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategorieRepository extends MongoRepository<Categorie, String> {
}
