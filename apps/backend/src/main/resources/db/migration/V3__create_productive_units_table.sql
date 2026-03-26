CREATE TABLE productive_units (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    area_hectares DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_productive_units_location ON productive_units USING GIST(location);
