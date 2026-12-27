-- Schema da tabela de vagas de estacionamento.
CREATE TABLE parking_spots (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    spot_number   VARCHAR(10)  NOT NULL,
    is_available  BOOLEAN      NOT NULL DEFAULT TRUE,
    reserved_at   DATETIME     NULL,
    CONSTRAINT uk_parking_spots_spot_number UNIQUE (spot_number)
);
