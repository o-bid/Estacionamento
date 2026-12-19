package com.estacionamento.estacionamento.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_spots", schema = "estacionamento")
@Data
public class ParkingSpot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String spotNumber;

    @Column(name = "is_available", columnDefinition = "TINYINT(1) DEEFAULT 1")
    private boolean isAvailable = true;

    @PreUpdate
    public void preUpdate() {
        if (!this.isAvailable && this.reservedAt == null) {
            this.reservedAt = LocalDateTime.now();
        }
    }

}
