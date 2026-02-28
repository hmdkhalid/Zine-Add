package com.example.zciad.controllers;

import com.example.zciad.services.AdminService;
import com.example.zciad.services.MagasinService;
import com.example.zciad.services.UserService;
import com.example.zciad.services.CategorieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:4400","http://10.7.0.100:4400" })
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private MagasinService magasinService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private CategorieService categorieService; // ✅ ajout du service

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Long>> getMetrics() {
        long totalUsers = userService.getTotalUsers();
        long totalmagasin = magasinService.getTotalMagasins();
        long totalAffectations = adminService.getTotalAffectations();
        long totalCategories = categorieService.getTotalCategories(); // ✅ nouvelle ligne

        Map<String, Long> metrics = new HashMap<>();
        metrics.put("totalUsers", totalUsers);
        metrics.put("totalmagasin", totalmagasin);
        metrics.put("totalAffectations", totalAffectations);
        metrics.put("totalCategories", totalCategories); // ✅ nouvelle ligne

        return ResponseEntity.ok(metrics);
    }
}
