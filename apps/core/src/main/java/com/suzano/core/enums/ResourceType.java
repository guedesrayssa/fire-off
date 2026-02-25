package com.suzano.core.enums;

/**
 * Tipos de recursos de combate a incêndio disponíveis para alocação.
 * Define características operacionais como velocidade média e tempo de mobilização.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum ResourceType {
    /**
     * Brigada terrestre de combate a incêndio (pessoal a pé).
     */
    BRIGADE("Brigada", 40.0, 20, 0.40),

    /**
     * Caminhão-pipa com tanque de água e equipamento de bombeamento.
     */
    TRUCK("Caminhão-Pipa", 70.0, 10, 0.30),

    /**
     * Veículo 4x4 para resposta rápida em terreno difícil.
     */
    VEHICLE_4X4("Veículo 4x4", 50.0, 10, 0.20),

    /**
     * Aeronave (helicóptero ou avião) para combate aéreo a incêndio.
     */
    AIRCRAFT("Aeronave", 250.0, 30, 0.10);

    private final String displayName;
    private final double averageSpeedKmh;
    private final int mobilizationTimeMinutes;
    private final double distributionRatio;

    ResourceType(String displayName, double averageSpeedKmh, int mobilizationTimeMinutes, double distributionRatio) {
        this.displayName = displayName;
        this.averageSpeedKmh = averageSpeedKmh;
        this.mobilizationTimeMinutes = mobilizationTimeMinutes;
        this.distributionRatio = distributionRatio;
    }

    /**
     * Retorna o nome de exibição do tipo de recurso.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna a velocidade média de deslocamento em km/h para este tipo de recurso.
     *
     * @return velocidade média em km/h
     */
    public double getAverageSpeedKmh() {
        return averageSpeedKmh;
    }

    /**
     * Retorna o tempo de mobilização/preparação em minutos.
     *
     * @return tempo de mobilização em minutos
     */
    public int getMobilizationTimeMinutes() {
        return mobilizationTimeMinutes;
    }

    /**
     * Retorna a proporção típica de distribuição em uma frota (soma 1.0 entre todos os tipos).
     *
     * @return proporção de distribuição
     */
    public double getDistributionRatio() {
        return distributionRatio;
    }

    /**
     * Calcula o tempo estimado de viagem até um destino.
     *
     * @param distanceKm distância em quilômetros
     * @return tempo total estimado em minutos (mobilização + deslocamento)
     */
    public double estimateTravelTimeMinutes(double distanceKm) {
        return mobilizationTimeMinutes + (distanceKm / averageSpeedKmh) * 60;
    }

    /**
     * Verifica se este tipo de recurso consegue alcançar o alvo dentro do tempo especificado.
     *
     * @param distanceKm distância até o alvo em quilômetros
     * @param maxMinutes tempo máximo permitido em minutos
     * @return true se consegue chegar no tempo limite
     */
    public boolean canReachWithin(double distanceKm, int maxMinutes) {
        return estimateTravelTimeMinutes(distanceKm) <= maxMinutes;
    }

    /**
     * Verifica se este tipo de recurso é terrestre.
     *
     * @return true se é recurso terrestre
     */
    public boolean isGroundBased() {
        return this != AIRCRAFT;
    }

    /**
     * Verifica se este tipo de recurso é aéreo.
     *
     * @return true se é recurso aéreo
     */
    public boolean isAerial() {
        return this == AIRCRAFT;
    }
}
