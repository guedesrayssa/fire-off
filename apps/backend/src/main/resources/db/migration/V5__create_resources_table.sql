CREATE TABLE resources (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    type resource_type NOT NULL,
    status resource_status NOT NULL DEFAULT 'AVAILABLE',
    location GEOGRAPHY(POINT, 4326) NOT NULL,
    base_station_id UUID NOT NULL REFERENCES base_stations(id),
    assigned_incident_id UUID,
    last_status_change TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_resources_type ON resources(type);
CREATE INDEX idx_resources_status ON resources(status);
CREATE INDEX idx_resources_location ON resources USING GIST(location);
CREATE INDEX idx_resources_base_station ON resources(base_station_id);
