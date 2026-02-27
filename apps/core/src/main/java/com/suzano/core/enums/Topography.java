package com.suzano.core.enums;

/**
 * Tipos de topografia do terreno.
 * Influencia a propagação do fogo e a dificuldade de combate.
 * Ainda em análise de iremos utilizar para o cálculo de risco,
 * mas pode ser útil para determinar a necessidade de recursos específicos (ex: aeronaves para terrenos montanhosos).
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum Topography {

    /**
     * Terreno plano - até 3% de declividade.
     */
    FLAT("Plano", 0.0, 3),

    /**
     * Terreno suave ondulado - 3% a 8% de declividade.
     */
    GENTLE("Suave ondulado", 0.1, 8),

    /**
     * Terreno ondulado - 8% a 20% de declividade.
     */
    ROLLING("Ondulado", 0.2, 20),

    /**
     * Terreno montanhoso - 20% a 45% de declividade.
     */
    HILLY("Montanhoso", 0.3, 45),

    /**
     * Terreno escarpado - acima de 45% de declividade.
     */
    STEEP("Escarpado", 0.4, 100);

    private final String displayName;
    private final double riskModifier;
    private final int maxSlopePercent;

    Topography(String displayName, double riskModifier, int maxSlopePercent) {
        this.displayName = displayName;
        this.riskModifier = riskModifier;
        this.maxSlopePercent = maxSlopePercent;
    }

    /**
     * Retorna o nome de exibição da topografia.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna o modificador de risco de propagação de incêndio.
     * Terrenos mais íngremes facilitam a propagação do fogo.
     *
     * @return modificador de risco entre 0.0 e 1.0
     */
    public double getRiskModifier() {
        return riskModifier;
    }

    /**
     * Retorna a declividade máxima em porcentagem para esta categoria.
     *
     * @return declividade máxima em %
     */
    public int getMaxSlopePercent() {
        return maxSlopePercent;
    }

    /**
     * Verifica se o terreno dificulta acesso de veículos terrestres.
     *
     * @return true se a declividade for >= 20%
     */
    public boolean isDifficultAccess() {
        return riskModifier >= 0.2;
    }

    /**
     * Verifica se o terreno requer suporte aéreo para combate efetivo.
     *
     * @return true se a declividade for >= 45%
     */
    public boolean requiresAerialSupport() {
        return this == HILLY || this == STEEP;
    }

    /**
     * Retorna a topografia adequada para uma declividade em porcentagem.
     *
     * @param slopePercent declividade em porcentagem
     * @return tipo de topografia correspondente
     */
    public static Topography fromSlope(double slopePercent) {
        if (slopePercent <= 3) return FLAT;
        if (slopePercent <= 8) return GENTLE;
        if (slopePercent <= 20) return ROLLING;
        if (slopePercent <= 45) return HILLY;
        return STEEP;
    }
}
