package com.example.zciad.dao.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockEntry {
    private int stock;
    private LocalDateTime expirationDate;
    private String innovationId; // ✅ Ajouté pour permettre le filtrage

}
