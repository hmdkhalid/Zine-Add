package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Innovation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InnovationRepository extends MongoRepository<Innovation, String> {

    List<Innovation> findByUserId(String userId);

    Innovation findFirstByUserIdAndMagasinIdAndEndDateIsNullOrderByStartDateDesc(String userId, String magasinId);


}
