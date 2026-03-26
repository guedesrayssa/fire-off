CREATE TABLE algorithm_configuration (
    id INT PRIMARY KEY,
    algorithm_type algorithm_type NOT NULL,
    cluster_size INT NOT NULL,
    weights JSONB NOT NULL
);

-- Inserir a configuração padrão (singleton)
INSERT INTO algorithm_configuration (id, algorithm_type, cluster_size, weights)
VALUES (
    1,
    'SUCCESSIVE_SHORTEST_PATH',
    3,
    '{"distance": 1.0, "severity": 1.0}'::jsonb
);
