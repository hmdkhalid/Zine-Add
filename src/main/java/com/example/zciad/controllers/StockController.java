package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Stock;
import com.example.zciad.dao.repositories.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stocks")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
public class StockController {

    @Autowired
    private StockRepository stockRepository;

    // Enregistrement des stocks
    @PostMapping("/{productId}")
    public String saveStock(
            @PathVariable String productId,
            @RequestBody List<Map<String, Object>> stocks
    ) {
        for (Map<String, Object> entry : stocks) {
            try {
                int quantity = (int) entry.get("stock");
                String expiration = (String) entry.get("expiration");
                Date expirationDate = new SimpleDateFormat("dd/MM/yyyy").parse(expiration);

                Stock stock = new Stock();
                stock.setProductId(productId);
                stock.setQuantityAdded(quantity);
                stock.setExpirationDate(expirationDate);

                stockRepository.save(stock);
            } catch (Exception e) {
                return "❌ Erreur : " + e.getMessage();
            }
        }
        return "✅ Stocks enregistrés pour le produit : " + productId;
    }

    // Lecture des stocks par productId

    @GetMapping("/product/{productId}")
    public List<Stock> getStockByProductId(@PathVariable String productId) {
        System.out.println("🔍 Recherche de stock pour productId : " + productId);
        List<Stock> stocks = stockRepository.findByProductId(productId);
        System.out.println("➡️ Résultat : " + stocks.size() + " stock(s)");
        return stocks;
    }

}