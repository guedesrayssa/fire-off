#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path

EXPECTED_RESULTS = [
    ("auth/registration/register-user-operator-success.yml", 201),
    ("auth/registration/register-user-executive-success.yml", 201),
    ("auth/registration/register-user-duplicate-email.yml", 400),
    ("auth/registration/register-user-invalid-email.yml", 400),
    ("auth/registration/register-user-short-password.yml", 400),
    ("auth/registration/register-user-missing-fields.yml", 400),
    ("auth/sessions/login/login-session-success.yml", 200),
    ("auth/sessions/login/login-session-invalid-credentials.yml", 401),
    ("auth/sessions/login/login-session-invalid-email.yml", 400),
    ("auth/sessions/login/login-session-missing-fields.yml", 400),
    ("auth/tokens/refresh/refresh-token-success.yml", 200),
    ("auth/tokens/refresh/refresh-token-invalid.yml", 401),
    ("auth/tokens/refresh/refresh-token-empty-body.yml", 400),
    ("bases/collection/list-bases-success.yml", 200),
    ("bases/collection/create-base-success.yml", 201),
    ("bases/collection/create-base-missing-required-fields.yml", 400),
    ("bases/collection/create-base-invalid-latitude.yml", 400),
    ("bases/collection/create-base-invalid-longitude.yml", 400),
    ("bases/item/get-base-by-id-success.yml", 200),
    ("bases/item/get-base-by-id-not-found.yml", 404),
    ("bases/item/get-base-by-id-invalid-format.yml", 400),
    ("resources/collection/list-resources.yml", 200),
    ("resources/collection/create-resource.yml", 201),
    ("resources/collection/create-resource-missing-fields.yml", 400),
    ("resources/collection/create-resource-invalid-latitude.yml", 400),
    ("resources/collection/create-resource-invalid-longitude.yml", 400),
    ("resources/collection/create-resource-invalid-type.yml", 400),
    ("resources/item/get-resource-by-id.yml", 200),
    ("resources/item/get-resource-by-id-not-found.yml", 404),
    ("resources/item/get-resource-by-id-invalid-format.yml", 400),
    ("resources/by-base/list-resources-by-base.yml", 200),
    ("resources/by-base/list-resources-by-base-invalid-format.yml", 400),
    ("resources/availability/list-available-resources.yml", 200),
    ("resources/collection/create-resource.yml", 201),
    ("resources/status/update-status-invalid-transition.yml", 409),
    ("resources/collection/create-resource.yml", 201),
    ("resources/status/update-status-with-force.yml", 200),
    ("resources/collection/create-resource.yml", 201),
    ("resources/status/update-status-dispatched.yml", 200),
    ("resources/status/update-status-maintenance.yml", 200),
    ("resources/status/update-status-resource-not-found.yml", 404),
    ("resources/status/update-status-empty-body.yml", 400),
    ("resources/status/update-status-invalid-value.yml", 400),
    ("productive-units/collection/list/list-productive-units-success.yml", 200),
    ("productive-units/collection/create/create-productive-unit-success.yml", 201),
    ("productive-units/collection/create/create-productive-unit-duplicate-code.yml", 409),
    ("productive-units/collection/create/create-productive-unit-missing-required-fields.yml", 400),
    ("productive-units/collection/create/create-productive-unit-invalid-latitude.yml", 400),
    ("productive-units/collection/create/create-productive-unit-invalid-longitude.yml", 400),
    ("productive-units/collection/create/create-productive-unit-invalid-area-hectares.yml", 400),
    ("productive-units/item/get-by-id/get-productive-unit-by-id-success.yml", 200),
    ("productive-units/item/get-by-id/get-productive-unit-by-id-not-found.yml", 404),
    ("productive-units/item/get-by-id/get-productive-unit-by-id-invalid-format.yml", 400),
    ("incidents/collection/create/create-incident-with-x-user-id-success.yml", 201),
    ("incidents/collection/create/create-incident-without-x-user-id-success.yml", 201),
    ("incidents/collection/create/create-incident-missing-required-fields-error.yml", 400),
    ("incidents/collection/create/create-incident-empty-sources-error.yml", 400),
    ("incidents/collection/create/create-incident-invalid-latitude-error.yml", 400),
    ("incidents/collection/create/create-incident-invalid-longitude-error.yml", 400),
    ("incidents/collection/create/create-incident-invalid-source-error.yml", 400),
    ("incidents/collection/list-incidents-success.yml", 200),
    ("incidents/active/list-active-incidents-success.yml", 200),
    ("incidents/item/get-incident-by-id-success.yml", 200),
    ("incidents/item/get-incident-by-id-not-found.yml", 404),
    ("incidents/confirmation/confirm-incident-with-user-id-success.yml", 200),
    ("incidents/confirmation/confirm-incident-without-user-id-success.yml", 200),
    ("incidents/confirmation/confirm-incident-not-found-failure.yml", 404),
    ("incidents/item/update/update-incident-with-productive-unit-success.yml", 200),
    ("incidents/item/update/update-incident-without-productive-unit-success.yml", 200),
    ("incidents/item/update/update-incident-validation-error.yml", 400),
    ("incidents/item/update/update-incident-productive-unit-not-found-error.yml", 404),
    ("incidents/item/update/update-incident-not-found-error.yml", 404),
    ("incidents/status/list-incidents-by-status-open-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-same-as-current-error.yml", 409),
    ("incidents/collection/create/create-incident-without-x-user-id-success.yml", 201),
    ("incidents/status/transitions/update-incident-status-waiting-operator-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-in-progress-success.yml", 200),
    ("incidents/status/list-incidents-by-status-in-progress-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-solved-success.yml", 200),
    ("incidents/status/transitions/reopen-resolved-incident-success.yml", 200),
    ("incidents/collection/create/create-incident-with-x-user-id-success.yml", 201),
    ("incidents/status/transitions/update-incident-status-waiting-operator-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-in-progress-success.yml", 200),
    ("incidents/resolution/resolve-incident-with-x-user-id-success.yml", 200),
    ("incidents/resolution/resolve-incident-already-resolved-error.yml", 409),
    ("incidents/collection/create/create-incident-without-x-user-id-success.yml", 201),
    ("incidents/status/transitions/update-incident-status-waiting-operator-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-in-progress-success.yml", 200),
    ("incidents/resolution/resolve-incident-without-x-user-id-success.yml", 200),
    ("incidents/status/transitions/update-incident-status-empty-body-error.yml", 400),
    ("incidents/status/transitions/update-incident-status-invalid-value-error.yml", 400),
    ("incidents/status/transitions/update-incident-status-not-found-error.yml", 404),
    ("incidents/status/list-incidents-by-status-invalid-failure.yml", 400),
    ("incidents/status/list-incidents-by-status-empty-failure.yml", 404),
    ("incidents/resolution/resolve-incident-not-found-error.yml", 404),
    ("incidents/nearby/list-nearby-incidents-success.yml", 200),
    ("incidents/nearby/list-nearby-incidents-with-status-filter-success.yml", 200),
    ("incidents/nearby/list-nearby-incidents-default-radius-success.yml", 200),
    ("incidents/nearby/list-nearby-incidents-missing-filter-by-status-failure.yml", 400),
    ("incidents/nearby/list-nearby-incidents-invalid-latitude-failure.yml", 400),
    ("incidents/nearby/list-nearby-incidents-invalid-longitude-failure.yml", 400),
    ("incidents/nearby/list-nearby-incidents-invalid-status-failure.yml", 400),
    ("incidents/nearby/list-nearby-incidents-invalid-filter-by-status-failure.yml", 400),
    ("incidents/item/delete/delete-incident-success.yml", 204),
    ("incidents/item/delete/delete-incident-not-found-error.yml", 404),
    ("auth/sessions/logout/logout-session-invalid-refresh-token.yml", 204),
    ("auth/sessions/logout/logout-session-empty-body.yml", 400),
    ("auth/sessions/logout/logout-session-success.yml", 204),
]


def main() -> int:
    if len(sys.argv) != 2:
        print("Uso: validate_full_run.py <relatorio-json>", file=sys.stderr)
        return 2

    report_path = Path(sys.argv[1])
    if not report_path.is_file():
        print(f"Relatorio nao encontrado: {report_path}", file=sys.stderr)
        return 2

    raw = json.loads(report_path.read_text())
    if not raw or "results" not in raw[0]:
        print("Formato de relatorio invalido.", file=sys.stderr)
        return 2

    results = raw[0]["results"]
    failures: list[str] = []

    if len(results) != len(EXPECTED_RESULTS):
        failures.append(
            f"Quantidade de requests divergente: esperado {len(EXPECTED_RESULTS)}, obtido {len(results)}."
        )

    for index, (expected_path, expected_status) in enumerate(EXPECTED_RESULTS):
        if index >= len(results):
            failures.append(f"Resultado ausente para {expected_path}.")
            continue

        result = results[index]
        actual_path = result.get("path")
        actual_status = result.get("response", {}).get("status")
        actual_error = result.get("error")

        if actual_path != expected_path:
            failures.append(
                f"Ordem divergente na posicao {index + 1}: esperado {expected_path}, obtido {actual_path}."
            )

        if actual_status != expected_status:
            failures.append(
                f"Status divergente em {expected_path}: esperado {expected_status}, obtido {actual_status}."
            )

        if actual_error:
            failures.append(f"Erro de execucao em {expected_path}: {actual_error}.")

    if failures:
        print("Validacao do full run falhou:", file=sys.stderr)
        for failure in failures:
            print(f"- {failure}", file=sys.stderr)
        return 1

    print(f"Validacao concluida com sucesso: {len(EXPECTED_RESULTS)} requests conferidos.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
