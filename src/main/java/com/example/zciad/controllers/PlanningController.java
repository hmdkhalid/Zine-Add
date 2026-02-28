package com.example.zciad.controllers;

import com.example.zciad.dao.entities.Notification;
import com.example.zciad.dao.entities.Planning;
import com.example.zciad.dao.entities.User;
import com.example.zciad.dao.entities.Magasin;
import com.example.zciad.dao.repositories.NotificationRepository;
import com.example.zciad.dao.repositories.PlanningRepository;
import com.example.zciad.dao.repositories.UserRepository;
import com.example.zciad.dao.repositories.MagasinRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/plannings")
@CrossOrigin(origins = {"http://localhost:4400", "http://localhost:8085"})
public class PlanningController {
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PlanningRepository planningRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MagasinRepository magasinRepository;

    @PostMapping("/add")
    public Planning createPlanning(@RequestBody Planning planning) {
        User superviseur = userRepository.findById(planning.getSuperviseurId())
                .orElseThrow(() -> new RuntimeException("Superviseur introuvable"));
        Magasin magasin = magasinRepository.findById(planning.getMagasinId())
                .orElseThrow(() -> new RuntimeException("Magasin introuvable"));

        planning.setSuperviseurNom(superviseur.getUsername());
        planning.setMagasinNom(magasin.getName());
        planning.setEtat("En attente");

        return planningRepository.save(planning);
    }

    @GetMapping
    public List<Planning> getAll() {
        return planningRepository.findAll();
    }

    @GetMapping("/superviseur/{id}")
    public List<Planning> getBySuperviseur(@PathVariable String id) {
        return planningRepository.findBySuperviseurId(id);
    }

    @PutMapping("/update/{id}")
    public Planning updatePlanning(@PathVariable String id, @RequestBody Planning updated) {
        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning introuvable"));

        User superviseur = userRepository.findById(updated.getSuperviseurId())
                .orElseThrow(() -> new RuntimeException("Superviseur introuvable"));
        Magasin magasin = magasinRepository.findById(updated.getMagasinId())
                .orElseThrow(() -> new RuntimeException("Magasin introuvable"));

        planning.setSuperviseurId(updated.getSuperviseurId());
        planning.setMagasinId(updated.getMagasinId());
        planning.setDateVisite(updated.getDateVisite());
        planning.setSuperviseurNom(superviseur.getUsername());
        planning.setMagasinNom(magasin.getName());

        return planningRepository.save(planning);
    }

    @PutMapping("/valider/{id}")
    public Planning validerPlanning(@PathVariable String id) {
        Planning planning = planningRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Planning introuvable"));

        planning.setEtat("Validé");
        Planning updated = planningRepository.save(planning);

        // ✅ Créer la notification pour l'admin
        User superviseur = userRepository.findById(planning.getSuperviseurId())
                .orElseThrow(() -> new RuntimeException("Superviseur introuvable"));

        userRepository.findAll().stream()
                .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
                .findFirst()
                .ifPresent(admin -> {
                    Notification notif = new Notification();
                    notif.setMessage("Le superviseur " + superviseur.getUsername() +
                            " a validé la visite au magasin " + planning.getMagasinNom());
                    notif.setSenderId(superviseur.getId());
                    notif.setReceiverId(admin.getId());
                    notif.setType("VALIDATION_VISITE");
                    notif.setLu(false);
                    notif.setDate(new Date());

                    notificationRepository.save(notif);
                    System.out.println("✅ Notification de validation sauvegardée pour admin: " + admin.getId());
                });

        return updated;
    }

    @DeleteMapping("/delete/{id}")
    public void deletePlanning(@PathVariable String id) {
        planningRepository.deleteById(id);
    }

    // ✅ Retourne tous les superviseurs
    @GetMapping("/superviseurs")
    public List<User> getSuperviseurs() {
        return userRepository.findAll().stream()
                .filter(user -> "SUPERVISEUR".equalsIgnoreCase(user.getRole()))
                .collect(Collectors.toList());
    }

    // ✅ Retourne tous les magasins
    @GetMapping("/magasins")
    public List<Magasin> getMagasins() {
        return magasinRepository.findAll();
    }

    // ✅ ENDPOINT CORRIGÉ - Notifications non lues
    @GetMapping("/notifications/admin/{adminId}")
    public ResponseEntity<List<Notification>> getAdminNotifications(@PathVariable String adminId) {
        System.out.println("🔍 Récupération notifications non lues pour admin: " + adminId);

        try {
            List<Notification> notifications = notificationRepository.findByReceiverIdAndLuFalse(adminId);
            System.out.println("📋 Notifications non lues trouvées: " + notifications.size());

            // ✅ Log détaillé pour débugger
            notifications.forEach(notif -> {
                System.out.println("📄 Notification NON LUE: " + notif.getMessage() +
                        " | ID: " + notif.getId() +
                        " | Type: " + notif.getType() +
                        " | Date: " + notif.getDate());
            });

            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            System.err.println("❌ Erreur récupération notifications: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of()); // Retourner liste vide en cas d'erreur
        }
    }

    // ✅ ENDPOINT CORRIGÉ - Notifications TOUTES (lues ou non)
    @GetMapping("/notifications/admin/{adminId}/all")
    public ResponseEntity<List<Notification>> getAllAdminNotifications(@PathVariable String adminId) {
        System.out.println("🔍 Récupération TOUTES les notifications pour admin: " + adminId);

        try {
            List<Notification> notifications = notificationRepository.findByReceiverId(adminId);
            System.out.println("📋 Total notifications trouvées: " + notifications.size());

            // ✅ Log des notifications pour débugger
            notifications.forEach(notif -> {
                System.out.println("📄 Notification: " + notif.getMessage() +
                        " | Lue: " + notif.isLu() +
                        " | Type: " + notif.getType() +
                        " | SenderId: " + notif.getSenderId() +
                        " | ReceiverId: " + notif.getReceiverId());
            });

            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            System.err.println("❌ Erreur récupération toutes notifications: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.ok(List.of()); // Retourner liste vide en cas d'erreur
        }
    }

    // ✅ CORRECTION: Endpoint pour recevoir les notifications de stock depuis Flutter
    @PostMapping("/notifications/stock-alert")
    public ResponseEntity<?> receiveStockAlert(@RequestBody Map<String, Object> requestBody) {
        try {
            System.out.println("🔔 Réception notification stock: " + requestBody);

            Notification notif = new Notification();
            notif.setMessage((String) requestBody.get("message"));
            notif.setSenderId((String) requestBody.get("senderId"));
            notif.setReceiverId((String) requestBody.get("receiverId"));
            notif.setType("STOCK_ALERT");
            notif.setDate(new Date());
            notif.setLu(false);

            // 🔍 Si receiverId n'est pas fourni, détecter automatiquement le premier ADMIN
            if (notif.getReceiverId() == null || notif.getReceiverId().isEmpty()) {
                userRepository.findAll().stream()
                        .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
                        .findFirst()
                        .ifPresent(admin -> {
                            notif.setReceiverId(admin.getId());
                            System.out.println("✅ Admin auto-détecté: " + admin.getId() + " (" + admin.getUsername() + ")");
                        });
            }

            // ✅ Validation avant sauvegarde
            if (notif.getReceiverId() == null || notif.getReceiverId().isEmpty()) {
                System.err.println("❌ Aucun admin trouvé pour recevoir la notification");
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Aucun admin trouvé pour recevoir la notification"
                ));
            }

            // ✅ Enregistrement
            Notification saved = notificationRepository.save(notif);
            System.out.println("✅ Notification stock sauvegardée avec ID: " + saved.getId());

            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "Notification stock enregistrée avec succès",
                    "notificationId", saved.getId()
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur sauvegarde notification stock: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Erreur lors de l'enregistrement: " + e.getMessage()
            ));
        }
    }

    @PutMapping("/notifications/mark-read/{id}")
    public ResponseEntity<?> markNotificationAsRead(@PathVariable String id) {
        try {
            Notification notif = notificationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Notification introuvable"));
            notif.setLu(true);
            notificationRepository.save(notif);
            System.out.println("✅ Notification marquée comme lue: " + id);
            return ResponseEntity.ok().body(Map.of("success", true, "message", "Notification marquée comme lue"));
        } catch (Exception e) {
            System.err.println("❌ Erreur marquage notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // ✅ ENDPOINT DE TEST AMÉLIORÉ pour créer une notification manuellement
    @PostMapping("/notifications/test")
    public ResponseEntity<?> createTestNotification(@RequestParam String adminId) {
        try {
            // ✅ Vérifier que l'admin existe
            User admin = userRepository.findById(adminId)
                    .orElseThrow(() -> new RuntimeException("Admin introuvable avec ID: " + adminId));

            System.out.println("🧪 Création notification test pour admin: " + admin.getUsername() + " (ID: " + adminId + ")");

            Notification testNotif = new Notification();
            testNotif.setMessage("🧪 Notification de test - " + new Date());
            testNotif.setSenderId("SYSTEM");
            testNotif.setReceiverId(adminId);
            testNotif.setType("TEST");
            testNotif.setDate(new Date());
            testNotif.setLu(false);

            Notification saved = notificationRepository.save(testNotif);
            System.out.println("✅ Notification de test créée avec ID: " + saved.getId());

            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "Notification de test créée",
                    "notificationId", saved.getId(),
                    "adminUsername", admin.getUsername()
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur création notification test: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // ✅ NOUVEL ENDPOINT - Liste tous les admins (pour débugger)
    @GetMapping("/admins")
    public ResponseEntity<List<User>> getAllAdmins() {
        try {
            List<User> admins = userRepository.findAll().stream()
                    .filter(user -> "ADMIN".equalsIgnoreCase(user.getRole()))
                    .collect(Collectors.toList());

            System.out.println("👥 Admins trouvés: " + admins.size());
            admins.forEach(admin -> {
                System.out.println("   - " + admin.getUsername() + " (ID: " + admin.getId() + ")");
            });

            return ResponseEntity.ok(admins);
        } catch (Exception e) {
            System.err.println("❌ Erreur récupération admins: " + e.getMessage());
            return ResponseEntity.ok(List.of());
        }
    }

    // ✅ NOUVEL ENDPOINT - Compter les notifications non lues
    @GetMapping("/notifications/admin/{adminId}/count")
    public ResponseEntity<Map<String, Object>> getUnreadNotificationCount(@PathVariable String adminId) {
        try {
            List<Notification> unreadNotifs = notificationRepository.findByReceiverIdAndLuFalse(adminId);
            int count = unreadNotifs.size();

            System.out.println("🔢 Notifications non lues pour admin " + adminId + ": " + count);

            return ResponseEntity.ok(Map.of(
                    "adminId", adminId,
                    "unreadCount", count,
                    "hasUnread", count > 0
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur comptage notifications: " + e.getMessage());
            return ResponseEntity.ok(Map.of(
                    "adminId", adminId,
                    "unreadCount", 0,
                    "hasUnread", false
            ));
        }
    }
}