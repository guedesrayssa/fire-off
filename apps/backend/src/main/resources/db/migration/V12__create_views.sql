-- View: Incidents with expected demand by level
CREATE VIEW v_incidents_with_demand AS
SELECT
    i.*,
    d.resource_type,
    d.quantity as expected_quantity
FROM incidents i
JOIN demand_by_level d ON d.level = i.level;

-- View: Suggestion status (pending, accepted, partially accepted)
CREATE VIEW v_suggestion_status AS
SELECT
    s.id as suggestion_id,
    s.incident_id,
    s.resource_type,
    s.suggested_quantity,
    s.algorithm,
    COUNT(d.id) as allocated_count,
    CASE
        WHEN COUNT(d.id) = 0 THEN 'PENDING'
        WHEN COUNT(d.id) >= s.suggested_quantity THEN 'FULLY_ACCEPTED'
        ELSE 'PARTIALLY_ACCEPTED'
    END as status
FROM allocation_suggestions s
LEFT JOIN allocation_decisions d ON d.suggestion_id = s.id
GROUP BY s.id;

-- View: Available resources grouped by type with centroid
CREATE VIEW v_available_resources AS
SELECT
    type,
    COUNT(*) as available_count,
    ST_Centroid(ST_Collect(location::geometry)) as centroid
FROM resources
WHERE status = 'AVAILABLE'
GROUP BY type;
