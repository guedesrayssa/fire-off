-- Atualizar cluster_size para valor válido (range: 1-10 km)
UPDATE algorithm_configuration SET cluster_size = 5 WHERE cluster_size < 1 OR cluster_size > 10;

-- Adicionar constraint de validação para cluster_size (1-10 km)
ALTER TABLE algorithm_configuration
ADD CONSTRAINT chk_cluster_size_range CHECK (cluster_size >= 1 AND cluster_size <= 10);
