CREATE TABLE allocation_decisions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    suggestion_id UUID REFERENCES allocation_suggestions(id),
    incident_id UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    resource_id UUID NOT NULL REFERENCES resources(id),
    origin allocation_origin NOT NULL,
    decided_by UUID NOT NULL REFERENCES users(id),
    decided_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_allocation_decisions_incident ON allocation_decisions(incident_id);
CREATE INDEX idx_allocation_decisions_suggestion ON allocation_decisions(suggestion_id);
CREATE INDEX idx_allocation_decisions_resource ON allocation_decisions(resource_id);
