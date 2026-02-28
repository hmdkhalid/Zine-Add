package com.example.zciad.dao.repositories;

import com.example.zciad.dao.entities.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByReceiverIdAndLuFalse(String receiverId);
    List<Notification> findByReceiverId(String receiverId);

}
