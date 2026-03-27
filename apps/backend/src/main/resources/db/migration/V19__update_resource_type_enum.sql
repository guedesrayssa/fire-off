-- Adicionar novos valores ao enum resource_type
-- NOTA: Em PostgreSQL, novos valores de enum precisam ser commitados antes de serem usados
ALTER TYPE resource_type ADD VALUE IF NOT EXISTS 'AIRPLANE';
ALTER TYPE resource_type ADD VALUE IF NOT EXISTS 'HELICOPTER';
ALTER TYPE resource_type ADD VALUE IF NOT EXISTS 'WATER_TRUCK';
ALTER TYPE resource_type ADD VALUE IF NOT EXISTS 'VEHICLE_4X2';
ALTER TYPE resource_type ADD VALUE IF NOT EXISTS 'UTILITY_VEHICLE';
