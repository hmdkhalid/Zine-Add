package com.example.zciad.services;

import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    // Ajouter un utilisateur
    public User addUser(User user) {
        return userRepository.save(user);
    }

    // Récupérer tous les utilisateurs
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Récupérer un utilisateur par ID
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    // Supprimer un utilisateur
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }
    public Optional<User> findByEmailAndPassword(String email, String password) {
        return userRepository.findByEmailAndPasswordIgnoreCase(email.trim(), password.trim());
    }


    public long getTotalUsers() {
        return userRepository.count(); // Si tu utilises un repository
    }
    public User updateUser(String id, User user) {
        if (userRepository.existsById(id)) {
            user.setId(id);
            return userRepository.save(user);
        }
        return null;
    }



}