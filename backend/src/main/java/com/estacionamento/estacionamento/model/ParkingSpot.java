package com.estacionamento.estacionamento.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_spots")
@Data
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String spotNumber;

    @Column(name = "is_available", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean isAvailable = true;

    @Column(name = "reserved_at")
    private LocalDateTime reservedAt;

    @PreUpdate
    public void preUpdate() {
        if (!this.isAvailable && this.reservedAt == null) {
            this.reservedAt = LocalDateTime.now();
        }
    }

}
