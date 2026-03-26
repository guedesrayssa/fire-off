CREATE TABLE demand_by_level (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    level INT NOT NULL CHECK (level BETWEEN 1 AND 5),
    resource_type resource_type NOT NULL,
    quantity INT NOT NULL CHECK (quantity >= 0),
    UNIQUE (level, resource_type)
);
