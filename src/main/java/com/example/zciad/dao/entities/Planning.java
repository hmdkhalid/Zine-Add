package com.example.zciad.dao.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "planning")
@Data
public class Planning {
    @Id
    private String id;

    private String magasinId;
    private String magasinNom;

    private String superviseurId;
    private String superviseurNom;

    private LocalDate dateVisite;
    private String etat; // "En attente", "Validé"
}
