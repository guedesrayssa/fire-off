package com.suzano.backend.incident.event;

import java.util.UUID;

/**
 * Evento publicado quando um novo incidente e criado.
 * <p>
 * Usado para disparar processamentos assincronos como calculo de risco.
 *
 * @param incidentId UUID do incidente criado
 * @param latitude   latitude da localizacao do incidente
 * @param longitude  longitude da localizacao do incidente
 */
public record IncidentCreatedEvent(
        UUID incidentId,
        double latitude,
        double longitude
) {
}
