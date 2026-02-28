package com.example.zciad.dao.entities;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "notifications")
public class Notification {
    @Id
    private String id;

    private String message;
    private String senderId;
    private String receiverId;
    private String type; // e.g., "VALIDATION_VISITE"
    private Date date = new Date();
    private boolean lu = false;
}
