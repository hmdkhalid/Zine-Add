package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    @Query("{ 'email': { $regex: ?0, $options: 'i' }, 'password': ?1 }")
    Optional<User> findByEmailAndPasswordIgnoreCase(String emailRegex, String password);    List<User> findByRole(String role);
    List<User> findByRoleAndSuperviseurId(String role, String superviseurId);

    Optional<User> findByEmail(String email);

}