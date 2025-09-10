package com.example.BhaktshieldAI;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.CreationTimestamp;

@Entity
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String type;   // e.g. CROWD_SURGE, MISSING_FOUND, SUSPICIOUS_BEHAVIOR

    @Column(columnDefinition = "TEXT")
    private String description;  // details about the alert

    private String cameraId;     // optional: which camera raised the alert

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime timestamp;

    // ✅ Default constructor (needed by JPA)
    public Alert() {}

    // ✅ Constructor without id (auto-generated, timestamp auto-set by Hibernate)
    public Alert(String type, String description, String cameraId) {
        this.type = type;
        this.description = description;
        this.cameraId = cameraId;
    }

    // ---------- Getters & Setters ----------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCameraId() { return cameraId; }
    public void setCameraId(String cameraId) { this.cameraId = cameraId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    // ---------- Debugging ----------
    @Override
    public String toString() {
        return "Alert{" +
                "id=" + id +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", cameraId='" + cameraId + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
