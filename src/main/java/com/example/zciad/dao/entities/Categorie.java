package com.example.zciad.dao.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Categorie {
    @Id
    private String id;
    private String nom;

    private String image; // ✅ image encodée en base64 directement depuis Angular
}
