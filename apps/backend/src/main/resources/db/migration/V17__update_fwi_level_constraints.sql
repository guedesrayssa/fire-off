-- Atualiza constraints para suportar 6 niveis de risco do FWI
-- conforme classificacao do Canadian Forest Fire Danger Rating System:
--   Level 1: Very Low  (FWI 0-1)
--   Level 2: Low       (FWI 2-4)
--   Level 3: Moderate  (FWI 5-8)
--   Level 4: High      (FWI 9-16)
--   Level 5: Very High (FWI 17-29)
--   Level 6: Extreme   (FWI 30+)

-- Atualiza tabela incidents
ALTER TABLE incidents DROP CONSTRAINT IF EXISTS incidents_risk_factor_check;
ALTER TABLE incidents DROP CONSTRAINT IF EXISTS incidents_level_check;

ALTER TABLE incidents ADD CONSTRAINT incidents_risk_factor_check CHECK (risk_factor >= 0);
ALTER TABLE incidents ADD CONSTRAINT incidents_level_check CHECK (level BETWEEN 1 AND 6);

-- Atualiza tabela demand_by_level
ALTER TABLE demand_by_level DROP CONSTRAINT IF EXISTS demand_by_level_level_check;
ALTER TABLE demand_by_level ADD CONSTRAINT demand_by_level_level_check CHECK (level BETWEEN 1 AND 6);
