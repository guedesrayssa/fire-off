-- Migrar dados existentes para os novos tipos de recursos
-- Esta migração roda em transação separada após V19 ter commitado os novos valores do enum

-- TRUCK -> WATER_TRUCK
UPDATE resources SET type = 'WATER_TRUCK' WHERE type = 'TRUCK';
UPDATE demand_by_level SET resource_type = 'WATER_TRUCK' WHERE resource_type = 'TRUCK';
UPDATE allocation_suggestions SET resource_type = 'WATER_TRUCK' WHERE resource_type = 'TRUCK';

-- AIRCRAFT -> AIRPLANE
UPDATE resources SET type = 'AIRPLANE' WHERE type = 'AIRCRAFT';
UPDATE demand_by_level SET resource_type = 'AIRPLANE' WHERE resource_type = 'AIRCRAFT';
UPDATE allocation_suggestions SET resource_type = 'AIRPLANE' WHERE resource_type = 'AIRCRAFT';

-- BRIGADE -> UTILITY_VEHICLE
UPDATE resources SET type = 'UTILITY_VEHICLE' WHERE type = 'BRIGADE';
UPDATE demand_by_level SET resource_type = 'UTILITY_VEHICLE' WHERE resource_type = 'BRIGADE';
UPDATE allocation_suggestions SET resource_type = 'UTILITY_VEHICLE' WHERE resource_type = 'BRIGADE';
