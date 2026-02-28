package com.example.zciad.dao.entities;

import lombok.*;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProduitInnovation {
    private String nom; // nom du produit
    private String imageBase64;
    private List<StockEntry> stocks;

}
