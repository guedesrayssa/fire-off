Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$collectionDir = Split-Path -Parent $scriptDir
$reportDir = if ($args.Count -gt 0) { $args[0] } else { (Join-Path $env:TEMP "fireoff-bruno-full") }
$envFile = Join-Path $collectionDir "environments/local.yml"
$jsonReport = Join-Path $reportDir "full-run.json"

if (-not (Test-Path $envFile)) {
    Write-Error "Arquivo de ambiente nao encontrado: $envFile"
    exit 1
}

New-Item -ItemType Directory -Force -Path $reportDir | Out-Null

$requests = @(
  "auth/registration",
  "auth/sessions/login",
  "auth/tokens/refresh",
  "bases/collection/list-bases-success.yml",
  "bases/collection/create-base-success.yml",
  "bases/collection/create-base-missing-required-fields.yml",
  "bases/collection/create-base-invalid-latitude.yml",
  "bases/collection/create-base-invalid-longitude.yml",
  "bases/item/get-base-by-id-success.yml",
  "bases/item/get-base-by-id-not-found.yml",
  "bases/item/get-base-by-id-invalid-format.yml",
  "resources/collection/list-resources.yml",
  "resources/collection/create-resource.yml",
  "resources/collection/create-resource-missing-fields.yml",
  "resources/collection/create-resource-invalid-latitude.yml",
  "resources/collection/create-resource-invalid-longitude.yml",
  "resources/collection/create-resource-invalid-type.yml",
  "resources/item/get-resource-by-id.yml",
  "resources/item/get-resource-by-id-not-found.yml",
  "resources/item/get-resource-by-id-invalid-format.yml",
  "resources/by-base/list-resources-by-base.yml",
  "resources/by-base/list-resources-by-base-invalid-format.yml",
  "resources/availability/list-available-resources.yml",
  "resources/collection/create-resource.yml",
  "resources/status/update-status-invalid-transition.yml",
  "resources/collection/create-resource.yml",
  "resources/status/update-status-with-force.yml",
  "resources/collection/create-resource.yml",
  "resources/status/update-status-dispatched.yml",
  "resources/status/update-status-maintenance.yml",
  "resources/status/update-status-resource-not-found.yml",
  "resources/status/update-status-empty-body.yml",
  "resources/status/update-status-invalid-value.yml",
  "productive-units/collection/list/list-productive-units-success.yml",
  "productive-units/collection/create/create-productive-unit-success.yml",
  "productive-units/collection/create/create-productive-unit-duplicate-code.yml",
  "productive-units/collection/create/create-productive-unit-missing-required-fields.yml",
  "productive-units/collection/create/create-productive-unit-invalid-latitude.yml",
  "productive-units/collection/create/create-productive-unit-invalid-longitude.yml",
  "productive-units/collection/create/create-productive-unit-invalid-area-hectares.yml",
  "productive-units/item/get-by-id/get-productive-unit-by-id-success.yml",
  "productive-units/item/get-by-id/get-productive-unit-by-id-not-found.yml",
  "productive-units/item/get-by-id/get-productive-unit-by-id-invalid-format.yml",
  "incidents/collection/create/create-incident-with-x-user-id-success.yml",
  "incidents/collection/create/create-incident-without-x-user-id-success.yml",
  "incidents/collection/create/create-incident-missing-required-fields-error.yml",
  "incidents/collection/create/create-incident-empty-sources-error.yml",
  "incidents/collection/create/create-incident-invalid-latitude-error.yml",
  "incidents/collection/create/create-incident-invalid-longitude-error.yml",
  "incidents/collection/create/create-incident-invalid-source-error.yml",
  "incidents/collection/list-incidents-success.yml",
  "incidents/active/list-active-incidents-success.yml",
  "incidents/item/get-incident-by-id-success.yml",
  "incidents/item/get-incident-by-id-not-found.yml",
  "incidents/confirmation/confirm-incident-with-user-id-success.yml",
  "incidents/confirmation/confirm-incident-without-user-id-success.yml",
  "incidents/confirmation/confirm-incident-not-found-failure.yml",
  "incidents/item/update/update-incident-with-productive-unit-success.yml",
  "incidents/item/update/update-incident-without-productive-unit-success.yml",
  "incidents/item/update/update-incident-validation-error.yml",
  "incidents/item/update/update-incident-productive-unit-not-found-error.yml",
  "incidents/item/update/update-incident-not-found-error.yml",
  "incidents/status/list-incidents-by-status-open-success.yml",
  "incidents/status/transitions/update-incident-status-same-as-current-error.yml",
  "incidents/collection/create/create-incident-without-x-user-id-success.yml",
  "incidents/status/transitions/update-incident-status-waiting-operator-success.yml",
  "incidents/status/transitions/update-incident-status-in-progress-success.yml",
  "incidents/status/list-incidents-by-status-in-progress-success.yml",
  "incidents/status/transitions/update-incident-status-solved-success.yml",
  "incidents/status/transitions/reopen-resolved-incident-success.yml",
  "incidents/collection/create/create-incident-with-x-user-id-success.yml",
  "incidents/status/transitions/update-incident-status-waiting-operator-success.yml",
  "incidents/status/transitions/update-incident-status-in-progress-success.yml",
  "incidents/resolution/resolve-incident-with-x-user-id-success.yml",
  "incidents/resolution/resolve-incident-already-resolved-error.yml",
  "incidents/collection/create/create-incident-without-x-user-id-success.yml",
  "incidents/status/transitions/update-incident-status-waiting-operator-success.yml",
  "incidents/status/transitions/update-incident-status-in-progress-success.yml",
  "incidents/resolution/resolve-incident-without-x-user-id-success.yml",
  "incidents/status/transitions/update-incident-status-empty-body-error.yml",
  "incidents/status/transitions/update-incident-status-invalid-value-error.yml",
  "incidents/status/transitions/update-incident-status-not-found-error.yml",
  "incidents/status/list-incidents-by-status-invalid-failure.yml",
  "incidents/status/list-incidents-by-status-empty-failure.yml",
  "incidents/resolution/resolve-incident-not-found-error.yml",
  "incidents/nearby/list-nearby-incidents-success.yml",
  "incidents/nearby/list-nearby-incidents-with-status-filter-success.yml",
  "incidents/nearby/list-nearby-incidents-default-radius-success.yml",
  "incidents/nearby/list-nearby-incidents-missing-filter-by-status-failure.yml",
  "incidents/nearby/list-nearby-incidents-invalid-latitude-failure.yml",
  "incidents/nearby/list-nearby-incidents-invalid-longitude-failure.yml",
  "incidents/nearby/list-nearby-incidents-invalid-status-failure.yml",
  "incidents/nearby/list-nearby-incidents-invalid-filter-by-status-failure.yml",
  "incidents/item/delete/delete-incident-success.yml",
  "incidents/item/delete/delete-incident-not-found-error.yml",
  "auth/sessions/logout/logout-session-invalid-refresh-token.yml",
  "auth/sessions/logout/logout-session-empty-body.yml",
  "auth/sessions/logout/logout-session-success.yml"
)

$resetVars = @(
  "--env-var", "accessToken=",
  "--env-var", "refreshToken=",
  "--env-var", "userId=",
  "--env-var", "incidentId=",
  "--env-var", "openIncidentId=",
  "--env-var", "waitingOperatorIncidentId=",
  "--env-var", "inProgressIncidentId=",
  "--env-var", "solvedIncidentId=",
  "--env-var", "baseId=",
  "--env-var", "baseName=",
  "--env-var", "baseStationId=",
  "--env-var", "baseStationName=",
  "--env-var", "selectedResourceId=",
  "--env-var", "selectedResourceName=",
  "--env-var", "availableResourceId=",
  "--env-var", "productiveUnitId=",
  "--env-var", "productiveUnitName=",
  "--env-var", "productiveUnitCode="
)

Set-Location $collectionDir

& bru run @requests -r --env-file $envFile --sandbox developer @resetVars --reporter-json $jsonReport
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& python $scriptDir/validate_full_run.py $jsonReport
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "Relatorio JSON: $jsonReport"
