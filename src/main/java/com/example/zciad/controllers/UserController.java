package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.repositories.MagasinRepository;
import com.example.zciad.dao.repositories.UserRepository;
import com.example.zciad.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

// ... imports
@RestController
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
@RequestMapping("/api/v2")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @PostMapping("/add")
    public ResponseEntity<User> addUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.addUser(user));
    }

    @GetMapping("/user")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody User loginRequest) {
        String email = loginRequest.getEmail().trim();
        String password = loginRequest.getPassword().trim();

        System.out.println("Tentative de connexion avec email : " + email + " et mot de passe : " + password);

        Optional<User> userOpt = userService.findByEmailAndPassword(email, password);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if ("Marchandiser".equalsIgnoreCase(user.getRole())
                    || "Superviseur".equalsIgnoreCase(user.getRole())
                    || "Admin".equalsIgnoreCase(user.getRole())) {

                return ResponseEntity.ok(Map.of(
                        "message", "Connexion réussie",
                        "role", user.getRole(),
                        "username", user.getUsername(),
                        "email", user.getEmail(), // ✅ Ajouté ici
                        "id", user.getId()
                ));
            } else {
                return ResponseEntity.status(401).body(Map.of("error", "Rôle inconnu"));
            }

        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Utilisateur ou mot de passe incorrect"));
        }
    }

    @GetMapping("/mes-magasins/{userId}")
    public List<Magasin> getMagasinsPourMarchandiser(@PathVariable String userId) {
        return userRepository.findById(userId)
                .filter(user -> "Marchandiser".equalsIgnoreCase(user.getRole()))
                .map(user -> magasinRepository.findAllById(user.getMagasinIds()))
                .orElse(Collections.emptyList());
    }

    @GetMapping("/mes-marchandiseurs/{superviseurId}")
    public List<Map<String, Object>> getMarchandiseursAvecMagasins(@PathVariable String superviseurId) {
        List<User> marchandiseurs = userRepository.findByRole("Marchandiser").stream()
                .filter(m -> superviseurId.equals(m.getSuperviseurId()))
                .collect(Collectors.toList());

        List<Map<String, Object>> result = new ArrayList<>();

        for (User m : marchandiseurs) {
            Map<String, Object> marchandiserMap = new HashMap<>();
            marchandiserMap.put("id", m.getId());
            marchandiserMap.put("username", m.getUsername());

            List<Magasin> magasins = magasinRepository.findAllById(m.getMagasinIds());
            marchandiserMap.put("magasins", magasins);

            result.add(marchandiserMap);
        }

        return result;
    }

    @PutMapping("/{id}")
    public User updateusers(@PathVariable("id") String id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @GetMapping("/user/superviseurs")
    public ResponseEntity<List<User>> getSuperviseurs() {
        List<User> superviseurs = userRepository.findByRole("Superviseur");
        return ResponseEntity.ok(superviseurs);
    }


}
