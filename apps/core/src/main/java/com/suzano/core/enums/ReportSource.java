package com.suzano.core.enums;

/**
 * Fonte de origem de um reporte de incêndio.
 * Classifica como o foco de incêndio foi detectado/reportado.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum ReportSource {

    /**
     * Detecção por satélite (ex: INPE, NASA FIRMS).
     */
    SATELLITE("Satélite", "Detecção automática por imagem de satélite", true, 0.85),

    /**
     * Observação de torre de vigilância.
     */
    TOWER("Torre de Vigilância", "Observação por operador em torre de incêndio", false, 0.95),

    /**
     * Reporte de patrulha terrestre.
     */
    PATROL("Patrulha", "Reporte de equipe de patrulha em campo", false, 0.90),

    /**
     * Reporte de cidadão.
     */
    CITIZEN("Cidadão", "Denúncia ou reporte de pessoa da comunidade", false, 0.70),

    /**
     * Alerta de sensor IoT.
     */
    SENSOR("Sensor IoT", "Alerta automático de sensor de temperatura/fumaça", true, 0.80),

    /**
     * Vigilância aérea.
     */
    AIRCRAFT("Vigilância Aérea", "Detecção durante voo de monitoramento", false, 0.95);

    private final String displayName;
    private final String description;
    private final boolean automated;
    private final double baseConfidence;

    ReportSource(String displayName, String description, boolean automated, double baseConfidence) {
        this.displayName = displayName;
        this.description = description;
        this.automated = automated;
        this.baseConfidence = baseConfidence;
    }

    /**
     * Retorna o nome de exibição da fonte.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna a descrição detalhada da fonte.
     *
     * @return descrição da fonte de reporte
     */
    public String getDescription() {
        return description;
    }

    /**
     * Verifica se a fonte é automatizada (sem intervenção humana).
     *
     * @return true se for detecção automática
     */
    public boolean isAutomated() {
        return automated;
    }

    /**
     * Verifica se a fonte é humana (requer observação/reporte manual).
     *
     * @return true se for detecção humana
     */
    public boolean isHuman() {
        return !automated;
    }

    /**
     * Retorna o nível de confiança base para esta fonte.
     * Pode ser ajustado por fatores como condições climáticas, histórico, etc.
     *
     * @return confiança base entre 0.0 e 1.0
     */
    public double getBaseConfidence() {
        return baseConfidence;
    }

    /**
     * Verifica se a fonte requer verificação adicional antes de acionar recursos.
     *
     * @return true se a confiança base for menor que 0.8
     */
    public boolean requiresVerification() {
        return baseConfidence < 0.80;
    }
}
