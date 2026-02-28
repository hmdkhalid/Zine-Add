package com.example.zciad.dao.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "magasins")
public class Magasin {

    @Id
    private String id;

    private String name;
    private double latitude;
    private double longitude;

    private String superviseurId;     // ✅ Identifiant du superviseur
    private String userId;            // ✅ Identifiant du marchandiseur

    // --- Getters & Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getSuperviseurId() {
        return superviseurId;
    }

    public void setSuperviseurId(String superviseurId) {
        this.superviseurId = superviseurId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
