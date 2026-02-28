package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.services.MagasinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/magasins")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})

public class MagasinController {

    private final MagasinService magasinService;

    @Autowired
    public MagasinController(MagasinService magasinService) {
        this.magasinService = magasinService;
    }

    @GetMapping
    public List<Magasin> getAllMagasins() {
        return magasinService.getAllMagasins();
    }

    @PostMapping
    public Magasin addMagasin(@RequestBody Magasin magasin) {
        return magasinService.addMagasin(magasin);
    }

    @GetMapping("/{id}")
    public Optional<Magasin> getMagasinById(@PathVariable("id") String id) {
        return magasinService.getMagasinById(id);
    }

    @PutMapping("/{id}")
    public Magasin updateMagasin(@PathVariable("id") String id, @RequestBody Magasin magasin) {
        return magasinService.updateMagasin(id, magasin);
    }

    @DeleteMapping("/{id}")
    public void deleteMagasin(@PathVariable("id") String id) {
        magasinService.deleteMagasin(id);
    }
}
