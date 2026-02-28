package com.example.zciad.services;

import com.example.zciad.dao.entities.Detection;
import com.example.zciad.dao.entities.Stock;
import com.example.zciad.dao.repositories.DetectionRepository;
import com.example.zciad.dao.repositories.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DetectionService {
    @Autowired
    private DetectionRepository detectionRepository;

    @Autowired
    private StockRepository stockRepository;

    public List<Detection> getByUserId(String userId) {
        return detectionRepository.findByUserId(userId);
    }

    public List<Detection> getByVisitId(String visitId) {
        return detectionRepository.findByVisitId(visitId);
    }

    public Detection saveDetection(Detection detection) {
        if (detection.getDetectedAt() == null) {
            detection.setDetectedAt(new Date());
        }
        return detectionRepository.save(detection);
    }

    public List<Detection> getAllDetections() {
        return detectionRepository.findAll();
    }

    public List<Detection> searchByProductName(String name) {
        return detectionRepository.findByProductNameContainingIgnoreCase(name);
    }

    public Detection updateDetection(Detection updatedDetection) {
        Detection existing = detectionRepository.findById(updatedDetection.getId())
                .orElseThrow(() -> new RuntimeException("Détection non trouvée"));

        existing.setPrice(updatedDetection.getPrice());
        existing.setNote(updatedDetection.getNote());
        existing.setCount(updatedDetection.getCount());
        existing.setProductName(updatedDetection.getProductName());

        return detectionRepository.save(existing);
    }

    public void deleteDetection(String id) {
        detectionRepository.deleteById(id);
    }
    public Detection getById(String id) {
        return detectionRepository.findById(id).orElse(null);
    }



    /**
     * Récupère toutes les détections avec leurs stocks associés via productId.
     */
    public List<Map<String, Object>> getDetectionsWithStock() {
        List<Detection> detections = detectionRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Detection detection : detections) {
            Map<String, Object> item = new HashMap<>();
            item.put("detection", detection);
            // 🔁 récupération des stocks par productId (et non detectionId)
            List<Stock> stocks = stockRepository.findByProductId(detection.getProductId());
            item.put("stocks", stocks);
            result.add(item);
        }

        return result;
    }
    public List<Detection> getByUserIdAndMagasinId(String userId, String magasinId) {
        return detectionRepository.findByUserIdAndMagasinId(userId, magasinId);
    }



}
