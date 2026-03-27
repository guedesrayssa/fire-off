-- Insere configuração padrão de demanda por nível de risco
-- Valores baseados no Fire Weather Index (FWI) do Canadian Forest Fire Danger Rating System

-- Level 1: Muito Baixo (FWI 0-1) - Monitoramento básico
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (1, 'VEHICLE_4X4', 1),
    (1, 'VEHICLE_4X2', 0),
    (1, 'UTILITY_VEHICLE', 0),
    (1, 'WATER_TRUCK', 0),
    (1, 'HELICOPTER', 0),
    (1, 'AIRPLANE', 0)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;

-- Level 2: Baixo (FWI 2-4) - Resposta leve
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (2, 'VEHICLE_4X4', 1),
    (2, 'VEHICLE_4X2', 1),
    (2, 'UTILITY_VEHICLE', 0),
    (2, 'WATER_TRUCK', 1),
    (2, 'HELICOPTER', 0),
    (2, 'AIRPLANE', 0)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;

-- Level 3: Moderado (FWI 5-8) - Mobilização preventiva
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (3, 'VEHICLE_4X4', 2),
    (3, 'VEHICLE_4X2', 1),
    (3, 'UTILITY_VEHICLE', 1),
    (3, 'WATER_TRUCK', 2),
    (3, 'HELICOPTER', 0),
    (3, 'AIRPLANE', 0)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;

-- Level 4: Alto (FWI 9-16) - Resposta rápida
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (4, 'VEHICLE_4X4', 2),
    (4, 'VEHICLE_4X2', 2),
    (4, 'UTILITY_VEHICLE', 1),
    (4, 'WATER_TRUCK', 3),
    (4, 'HELICOPTER', 1),
    (4, 'AIRPLANE', 0)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;

-- Level 5: Muito Alto (FWI 17-29) - Máxima mobilização
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (5, 'VEHICLE_4X4', 3),
    (5, 'VEHICLE_4X2', 2),
    (5, 'UTILITY_VEHICLE', 2),
    (5, 'WATER_TRUCK', 4),
    (5, 'HELICOPTER', 1),
    (5, 'AIRPLANE', 1)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;

-- Level 6: Extremo (FWI 30+) - Emergência total
INSERT INTO demand_by_level (level, resource_type, quantity) VALUES
    (6, 'VEHICLE_4X4', 4),
    (6, 'VEHICLE_4X2', 3),
    (6, 'UTILITY_VEHICLE', 2),
    (6, 'WATER_TRUCK', 5),
    (6, 'HELICOPTER', 2),
    (6, 'AIRPLANE', 1)
ON CONFLICT (level, resource_type) DO UPDATE SET quantity = EXCLUDED.quantity;
