package com.example.zciad.services;

import com.example.zciad.dao.entities.Stock;
import com.example.zciad.dao.repositories.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StockService {

    @Autowired
    private StockRepository stockRepository;

    // Enregistrer un nouveau stock
    public Stock saveStock(Stock stock) {
        return stockRepository.save(stock);
    }

    // Récupérer les stocks d'un produit
    public List<Stock> getStocksByProductId(String productId) {
        return stockRepository.findByProductId(productId);
    }

    // Optionnel : mettre à jour un stock existant
    public Stock updateStock(String id, Stock stockDetails) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé"));

        stock.setQuantityAdded(stockDetails.getQuantityAdded());
        stock.setExpirationDate(stockDetails.getExpirationDate());

        return stockRepository.save(stock);
    }

    // Supprimer un stock
    public void deleteStock(String id) {
        stockRepository.deleteById(id);
    }
}
