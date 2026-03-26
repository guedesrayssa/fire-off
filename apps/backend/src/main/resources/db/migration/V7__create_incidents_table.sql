CREATE TABLE incidents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    risk_factor DOUBLE PRECISION NOT NULL CHECK (risk_factor >= 0 AND risk_factor <= 5),
    level INT NOT NULL CHECK (level BETWEEN 1 AND 5),
    status incident_status NOT NULL DEFAULT 'OPEN',
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    productive_unit_id UUID REFERENCES productive_units(id),
    created_by UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    solved_at TIMESTAMPTZ
);

CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_incidents_level ON incidents(level);
CREATE INDEX idx_incidents_location ON incidents USING GIST(location);
CREATE INDEX idx_incidents_created_at ON incidents(created_at DESC);
