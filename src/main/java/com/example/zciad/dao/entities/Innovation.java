// Innovation.java
package com.example.zciad.dao.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Document(collection = "innovations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Innovation {
    @Id
    private String id;
    private String categorieNom; // nom de catégorie
    private String username;     // utilisateur connecté
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String magasinNom;     // ✅ Ajout requis
    private String visitId;

    private List<ProduitInnovation> produits; // liste des produits avec stock

    private String magasinId;
    // Innovation.java
    private String userId; // ID du marchandiser



}
