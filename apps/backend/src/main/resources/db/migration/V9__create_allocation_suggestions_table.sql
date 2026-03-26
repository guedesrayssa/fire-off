CREATE TABLE allocation_suggestions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    resource_type resource_type NOT NULL,
    suggested_quantity INT NOT NULL CHECK (suggested_quantity > 0),
    algorithm algorithm_type NOT NULL,
    unit_cost DOUBLE PRECISION,
    total_cost DOUBLE PRECISION,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_allocation_suggestions_incident ON allocation_suggestions(incident_id);
CREATE INDEX idx_allocation_suggestions_created ON allocation_suggestions(created_at DESC);
