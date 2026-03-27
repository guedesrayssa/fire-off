package com.suzano.backend.incident.event;

import java.util.UUID;

/**
 * Evento publicado quando um incidente e resolvido (status SOLVED).
 * <p>
 * Usado para disparar liberacao de recursos alocados ao incidente.
 *
 * @param incidentId UUID do incidente resolvido
 */
public record IncidentSolvedEvent(UUID incidentId) {
}
