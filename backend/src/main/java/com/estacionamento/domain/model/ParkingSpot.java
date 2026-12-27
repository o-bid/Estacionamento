package com.estacionamento.domain.model;

import com.estacionamento.domain.exception.InvalidVehiclePlateException;
import com.estacionamento.domain.exception.ParkingSpotAlreadyReservedException;
import com.estacionamento.domain.exception.ParkingSpotNotReservedException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Agregado que representa uma vaga de estacionamento.
 *
 * <p>As regras de negócio (reserva, liberação, placa) vivem no próprio domínio,
 * mantendo o modelo rico e a camada de aplicação orquestradora.</p>
 */
@Entity
@Table(name = "parking_spots")
@Getter
public class ParkingSpot {

    /**
     * Placa brasileira: antiga (ABC1234) ou Mercosul (ABC1D23).
     */
    private static final Pattern PLATE_PATTERN =
            Pattern.compile("^[A-Z]{3}([0-9]{4}|[0-9][A-Z0-9]{2}[0-9])$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "spot_number", nullable = false, unique = true, length = 10)
    private String spotNumber;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(name = "reserved_at")
    private LocalDateTime reservedAt;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "type", nullable = false, length = 20)
    private SpotType type = SpotType.CARRO;

    @Column(name = "plate", length = 7)
    private String plate;

    /** Somente para JPA. */
    protected ParkingSpot() {
    }

    /**
     * Cria uma vaga disponível com o número e o tipo informados.
     */
    public static ParkingSpot create(String spotNumber, SpotType type) {
        ParkingSpot spot = new ParkingSpot();
        spot.spotNumber = normalizeNumber(spotNumber);
        spot.type = type == null ? SpotType.CARRO : type;
        return spot;
    }

    /**
     * Normaliza o número da vaga (maiúsculas e sem espaços nas pontas).
     */
    public static String normalizeNumber(String spotNumber) {
        return spotNumber == null ? null : spotNumber.trim().toUpperCase();
    }

    /**
     * Reserva a vaga para um veículo, aplicando as regras de negócio.
     *
     * @param plate placa do veículo (opcional); quando informada, é validada e normalizada
     * @throws ParkingSpotAlreadyReservedException se a vaga já estiver reservada
     * @throws InvalidVehiclePlateException        se a placa não seguir o padrão brasileiro
     */
    public void reserve(String plate) {
        if (!this.available) {
            throw new ParkingSpotAlreadyReservedException();
        }
        this.plate = normalizePlate(plate);
        this.available = false;
        this.reservedAt = LocalDateTime.now();
    }

    /**
     * Libera a vaga, removendo a placa e a data da reserva.
     *
     * @throws ParkingSpotNotReservedException se a vaga não estiver reservada
     */
    public void release() {
        if (this.available) {
            throw new ParkingSpotNotReservedException();
        }
        this.available = true;
        this.plate = null;
        this.reservedAt = null;
    }

    /**
     * Atualiza as informações editáveis da vaga (número e tipo).
     */
    public void changeDetails(String newNumber, SpotType newType) {
        this.spotNumber = normalizeNumber(newNumber);
        this.type = newType;
    }

    private static String normalizePlate(String rawPlate) {
        if (rawPlate == null || rawPlate.isBlank()) {
            return null;
        }
        String normalized = rawPlate.trim().toUpperCase().replace("-", "");
        if (!PLATE_PATTERN.matcher(normalized).matches()) {
            throw new InvalidVehiclePlateException(rawPlate.trim());
        }
        return normalized;
    }
}
