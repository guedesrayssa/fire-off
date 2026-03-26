-- Add FK from resources.assigned_incident_id to incidents.id
-- This is separate because incidents table must exist first
ALTER TABLE resources
    ADD CONSTRAINT fk_resources_incident
    FOREIGN KEY (assigned_incident_id) REFERENCES incidents(id);
