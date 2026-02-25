package com.suzano.core.geo;

import java.util.Objects;

/**
 * Ponto geográfico imutável com latitude, longitude e altitude opcional.
 * Utilizado para representar localizações de recursos, ocorrências e unidades.
 *
 * @param latitude Latitude em graus decimais (-90 a 90)
 * @param longitude Longitude em graus decimais (-180 a 180)
 * @param altitude Altitude em metros acima do nível do mar (opcional, padrão 0)
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public record GeoPoint(double latitude, double longitude, double altitude) {

    /**
     * Cria um GeoPoint com as coordenadas especificadas.
     * Valida que latitude e longitude estejam dentro dos intervalos válidos.
     */
    public GeoPoint {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude deve estar entre -90 e 90 graus");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude deve estar entre -180 e 180 graus");
        }
    }

    /**
     * Cria um GeoPoint ao nível do mar (altitude = 0).
     *
     * @param latitude latitude em graus decimais
     * @param longitude longitude em graus decimais
     */
    public GeoPoint(double latitude, double longitude) {
        this(latitude, longitude, 0.0);
    }

    /**
     * Calcula a distância até outro ponto usando a aproximação equirretangular rápida.
     * Precisa para distâncias até ~500km.
     *
     * @param other o ponto de destino
     * @return distância em quilômetros
     */
    public double distanceTo(GeoPoint other) {
        return GeoUtils.fastDistance(this, other);
    }

    /**
     * Calcula a distância precisa até outro ponto usando a fórmula de Haversine.
     *
     * @param other o ponto de destino
     * @return distância em quilômetros
     */
    public double preciseDistanceTo(GeoPoint other) {
        return GeoUtils.haversine(this, other);
    }

    /**
     * Calcula a diferença de altitude até outro ponto.
     *
     * @param other o ponto de destino
     * @return diferença de altitude em metros (positivo se o outro for mais alto)
     */
    public double altitudeDifferenceTo(GeoPoint other) {
        return other.altitude - this.altitude;
    }

    /**
     * Cria um novo GeoPoint com uma altitude atualizada.
     *
     * @param newAltitude nova altitude em metros
     * @return novo GeoPoint com a altitude atualizada
     */
    public GeoPoint withAltitude(double newAltitude) {
        return new GeoPoint(latitude, longitude, newAltitude);
    }

    /**
     * Verifica se este ponto está dentro da distância especificada de outro ponto.
     *
     * @param other o ponto de destino
     * @param maxDistanceKm distância máxima em quilômetros
     * @return true se estiver dentro da distância especificada
     */
    public boolean isWithin(GeoPoint other, double maxDistanceKm) {
        return distanceTo(other) <= maxDistanceKm;
    }

    /**
     * Retorna a latitude (alias para legibilidade).
     *
     * @return latitude em graus decimais
     */
    public double lat() {
        return latitude;
    }

    /**
     * Retorna a longitude (alias para legibilidade).
     *
     * @return longitude em graus decimais
     */
    public double lon() {
        return longitude;
    }

    @Override
    public String toString() {
        return String.format("GeoPoint[%.6f, %.6f, %.1fm]", latitude, longitude, altitude);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GeoPoint other)) return false;
        return Double.compare(latitude, other.latitude) == 0
            && Double.compare(longitude, other.longitude) == 0
            && Double.compare(altitude, other.altitude) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude, altitude);
    }
}
