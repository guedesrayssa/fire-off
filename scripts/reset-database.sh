#!/bin/bash

# Reset Database Script
# This script cleans up the Suzano Fire database:
# - Deletes all allocation decisions
# - Deletes all allocation suggestions
# - Sets all resources to AVAILABLE status
# - Deletes all incidents

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="${SCRIPT_DIR}/../apps/backend/src/main/resources/.env"

# Load environment variables from .env file if it exists
if [ -f "$ENV_FILE" ]; then
    while IFS='=' read -r key value; do
        # Skip comments and empty lines
        [[ "$key" =~ ^#.*$ ]] && continue
        [[ -z "$key" ]] && continue
        # Remove any surrounding quotes from value
        value="${value%\"}"
        value="${value#\"}"
        export "$key=$value"
    done < "$ENV_FILE"
fi

# Extract connection details from DATABASE_URL
# Format: jdbc:postgresql://host:port/database?params
if [ -z "$DATABASE_URL" ]; then
    echo "ERROR: DATABASE_URL not set"
    exit 1
fi

# Remove jdbc: prefix and extract parts
DB_URL=$(echo "$DATABASE_URL" | sed 's/^jdbc://')
DB_HOST=$(echo "$DB_URL" | sed -n 's|postgresql://\([^:]*\):.*|\1|p')
DB_PORT=$(echo "$DB_URL" | sed -n 's|postgresql://[^:]*:\([0-9]*\)/.*|\1|p')
DB_NAME=$(echo "$DB_URL" | sed -n 's|postgresql://[^/]*/\([^?]*\).*|\1|p')

if [ -z "$DATABASE_USERNAME" ] || [ -z "$DATABASE_PASSWORD" ]; then
    echo "ERROR: DATABASE_USERNAME or DATABASE_PASSWORD not set"
    exit 1
fi

echo "=== Suzano Fire Database Reset ==="
echo "Host: $DB_HOST"
echo "Port: $DB_PORT"
echo "Database: $DB_NAME"
echo ""

# Execute cleanup SQL using environment variables for authentication
echo "Executing cleanup..."
PGPASSWORD="$DATABASE_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DATABASE_USERNAME" -d "$DB_NAME" <<EOF
-- Delete allocation decisions first (references incidents, suggestions, resources)
DELETE FROM allocation_decisions;

-- Delete allocation suggestions (references incidents)
DELETE FROM allocation_suggestions;

-- Update all resources: set to AVAILABLE and unassign from incidents
UPDATE resources SET status = 'AVAILABLE', assigned_incident_id = NULL, last_status_change = NOW();

-- Delete all incidents
DELETE FROM incidents;

-- Show final counts
SELECT '=== Final State ===' as info;
SELECT 'incidents' as table_name, COUNT(*) as count FROM incidents
UNION ALL
SELECT 'allocation_suggestions', COUNT(*) FROM allocation_suggestions
UNION ALL
SELECT 'allocation_decisions', COUNT(*) FROM allocation_decisions
UNION ALL
SELECT 'resources (total)', COUNT(*) FROM resources
UNION ALL
SELECT 'resources (available)', COUNT(*) FROM resources WHERE status = 'AVAILABLE';
EOF

echo ""
echo "Database reset complete!"
