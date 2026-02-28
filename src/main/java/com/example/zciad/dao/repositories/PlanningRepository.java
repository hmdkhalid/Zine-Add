package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Planning;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PlanningRepository extends MongoRepository<Planning, String> {
    List<Planning> findBySuperviseurId(String superviseurId);
}
