package com.example.zciad.dao.entities;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StockRequest {
    private String productName;
    private int stock;
    private LocalDate expirationDate;
}
