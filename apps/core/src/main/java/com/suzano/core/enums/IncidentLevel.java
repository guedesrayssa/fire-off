package com.suzano.core.enums;

/**
 * Nível de severidade de um incidente, determina a prioridade de alocação de recursos.
 * Define o número mínimo de recursos e o tempo máximo de resposta esperado.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum IncidentLevel {

    /**
     * Nível baixo - incidente pequeno, resposta rápida e limitada necessária.
     */
    LOW(1, "Baixo", "Incidente pequeno, resposta rápida e limitada necessária"),

    /**
     * Nível médio - incidente moderado, resposta coordenada necessária.
     */
    MEDIUM(2, "Médio", "Incidente moderado, resposta coordenada necessária"),

    /**
     * Nível alto - incidente significativo, ameaça a ativos, resposta urgente necessária.
     */
    HIGH(3, "Alto", "Incidente significativo, ameaça a ativos, resposta urgente necessária"),

    /**
     * Nível crítico - ameaça imediata à vida ou ativos críticos, resposta máxima necessária.
     */
    CRITICAL(4, "Crítico", "Incidente crítico, ameaça imediata à vida ou ativos críticos, resposta máxima necessária");

    private final int priority;
    private final String displayName;
    private final String description;

    IncidentLevel(int priority, String displayName, String description) {
        this.priority = priority;
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Retorna a prioridade numérica do nível.
     *
     * @return prioridade (1-4)
     */
    public int getPriority() {
        return priority;
    }

    /**
     * Retorna o nome de exibição do nível.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna a descrição detalhada do nível.
     *
     * @return descrição do nível
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retorna o número mínimo de recursos recomendados para este nível.
     *
     * @return quantidade mínima de recursos
     */
    public int getMinimumResources() {
        return switch (this) {
            case LOW -> 1;
            case MEDIUM -> 3;
            case HIGH -> 5;
            case CRITICAL -> 10;
        };
    }

    /**
     * Retorna o tempo máximo de resposta em minutos para este nível.
     *
     * @return tempo máximo em minutos
     */
    public int getMaxResponseTimeMinutes() {
        return switch (this) {
            case LOW -> 120;
            case MEDIUM -> 60;
            case HIGH -> 30;
            case CRITICAL -> 15;
        };
    }

    /**
     * Escala para o próximo nível mais alto se possível.
     *
     * @return o nível escalado, ou CRITICAL se já estiver no máximo
     */
    public IncidentLevel escalate() {
        return switch (this) {
            case LOW -> MEDIUM;
            case MEDIUM -> HIGH;
            case HIGH -> CRITICAL;
            case CRITICAL -> CRITICAL;
        };
    }

    /**
     * Cria um nível de incidente a partir de um fator de risco numérico (escala 0-5).
     *
     * @param riskFactor o fator de risco de 0 a 5
     * @return o nível de incidente correspondente
     */
    public static IncidentLevel fromRiskFactor(double riskFactor) {
        if (riskFactor <= 1.0) return LOW;
        if (riskFactor <= 2.5) return MEDIUM;
        if (riskFactor <= 4.0) return HIGH;
        return CRITICAL;
    }
}
