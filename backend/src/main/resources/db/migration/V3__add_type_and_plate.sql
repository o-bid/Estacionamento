-- Detalhes da vaga: tipo (carro/moto/acessível) e placa do veículo quando reservada.
ALTER TABLE parking_spots ADD COLUMN type VARCHAR(20) NOT NULL DEFAULT 'CARRO';
ALTER TABLE parking_spots ADD COLUMN plate VARCHAR(7) NULL;
