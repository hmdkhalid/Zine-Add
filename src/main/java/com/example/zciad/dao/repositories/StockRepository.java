package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Stock;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface StockRepository extends MongoRepository<Stock, String> {
    List<Stock> findByProductId(String productId);


}
