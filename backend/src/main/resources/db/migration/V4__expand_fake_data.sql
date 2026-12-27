-- Dados fake para teste e demonstração do sistema.
-- 20 vagas no total, com tipos variados e algumas ocupadas com placas.

-- Novas vagas (C e D)
INSERT INTO parking_spots (spot_number, is_available, type) VALUES
    ('C1', TRUE, 'CARRO'),
    ('C2', TRUE, 'CARRO'),
    ('C3', TRUE, 'CARRO'),
    ('C4', TRUE, 'MOTO'),
    ('C5', TRUE, 'ACESSIVEL'),
    ('D1', TRUE, 'CARRO'),
    ('D2', TRUE, 'CARRO'),
    ('D3', TRUE, 'CARRO'),
    ('D4', TRUE, 'MOTO'),
    ('D5', TRUE, 'CARRO');

-- Tipos nas vagas já existentes
UPDATE parking_spots SET type = 'ACESSIVEL' WHERE spot_number IN ('A5', 'B5');
UPDATE parking_spots SET type = 'MOTO' WHERE spot_number IN ('A4', 'B4');

-- Vagas ocupadas fake (placas brasileiras, formato antigo e Mercosul)
UPDATE parking_spots
   SET is_available = FALSE, plate = 'ABC1D23', reserved_at = '2026-12-20 08:15:00'
 WHERE spot_number = 'A2';

UPDATE parking_spots
   SET is_available = FALSE, plate = 'DEF5678', reserved_at = '2026-12-26 19:40:00'
 WHERE spot_number = 'B1';

UPDATE parking_spots
   SET is_available = FALSE, plate = 'GHI9J12', reserved_at = '2026-12-27 07:05:00'
 WHERE spot_number = 'C2';

UPDATE parking_spots
   SET is_available = FALSE, plate = 'KLM3N45', reserved_at = '2026-12-25 22:30:00'
 WHERE spot_number = 'D1';

UPDATE parking_spots
   SET is_available = FALSE, plate = 'PQR7S89', reserved_at = '2026-12-24 13:20:00'
 WHERE spot_number = 'B3';
