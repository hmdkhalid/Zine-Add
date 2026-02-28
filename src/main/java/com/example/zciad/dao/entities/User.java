package com.example.zciad.dao.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "users")
public class
    User {
    @Id
    private String id;
    private String username;
    private String email;
    private String password;
    private String role;
    private List<String> magasinIds;
    private String superviseurId; // pour les marchandiseurs



    // Constructeurs
    public User() {}

    public User(String username, String email, String password, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // Getters et Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public  String getSuperviseurId() {
        return superviseurId;
    }

    public void setSuperviseurId(String superviseurId) {
        this.superviseurId = superviseurId;
    }

    public List<String> getMagasinIds() {
        return magasinIds;
    }

    public void setMagasinIds(List<String> magasinIds) {
        this.magasinIds = magasinIds;
    }
}