-- Altera coluna sources de report_source[] para varchar[]
-- Permite maior flexibilidade no mapeamento JPA

ALTER TABLE reports
    ALTER COLUMN sources TYPE varchar[]
    USING sources::text[]::varchar[];
