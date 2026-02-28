package com.example.zciad.dao.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Document(collection = "visites")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Visite {
    @Id
    private String id;

    private String userId;         // ID du marchandiser
    private String magasinNom;     // Nom du magasin

    private Date startDate;
    private Date endDate;

    private List<String> detectionIds;   // Liste des ID des détections faites durant la visite
    private List<String> innovationIds;  // Liste des ID des innovations faites durant la visite
}
