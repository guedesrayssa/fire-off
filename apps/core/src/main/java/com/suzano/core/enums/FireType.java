package com.suzano.core.enums;

/**
 * Classificação de tipos de incêndio baseada na camada de combustão e comportamento.
 * Determina a estratégia de combate e os recursos necessários.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum FireType {
    /**
     * Fogo queimando material orgânico subterrâneo (turfa, raízes).
     */
    GROUND("Subterrâneo", "Combustão em material orgânico subsuperficial"),

    /**
     * Fogo queimando vegetação de superfície (gramíneas, arbustos).
     */
    SURFACE("Rasteiro", "Combustão de vegetação rasteira e cobertura do solo"),

    /**
     * Fogo queimando na copa das árvores, se espalhando de copa em copa.
     */
    CROWN("Copa", "Fogo na copa das árvores propagando entre copas"),

    /**
     * Combinação de múltiplos tipos de fogo.
     */
    MIXED("Misto", "Múltiplos tipos de fogo presentes simultaneamente");

    private final String displayName;
    private final String description;

    FireType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Retorna o nome de exibição do tipo de fogo.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna a descrição detalhada do tipo de fogo.
     *
     * @return descrição do tipo
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retorna a dificuldade relativa de combate (escala 1-4).
     *
     * @return nível de dificuldade
     */
    public int getDifficultyRating() {
        return switch (this) {
            case SURFACE -> 1;
            case GROUND -> 2;
            case MIXED -> 3;
            case CROWN -> 4;
        };
    }

    /**
     * Verifica se este tipo de fogo requer recursos aéreos para combate efetivo.
     *
     * @return true se suporte aéreo é necessário
     */
    public boolean requiresAerialSupport() {
        return this == CROWN || this == MIXED;
    }

    /**
     * Retorna o número mínimo recomendado de recursos baseado no tipo de fogo.
     *
     * @return quantidade mínima de recursos
     */
    public int getRecommendedMinimumResources() {
        return switch (this) {
            case SURFACE -> 2;
            case GROUND -> 3;
            case MIXED -> 5;
            case CROWN -> 7;
        };
    }

    /**
     * Verifica se bombardeio de água é efetivo contra este tipo de fogo.
     *
     * @return true se bombardeio de água é efetivo
     */
    public boolean isWaterBombingEffective() {
        return this == SURFACE || this == CROWN || this == MIXED;
    }
}
