package com.suzano.core.enums;

/**
 * Tipos de bioma brasileiros.
 * Usado para classificar a região de uma unidade produtiva e calcular o risco de incêndio.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum Biome {

    /**
     * Mata Atlântica - bioma costeiro com alta biodiversidade.
     */
    MATA_ATLANTICA("Mata Atlântica", 0.15),

    /**
     * Cerrado - savana brasileira, segundo maior bioma.
     */
    CERRADO("Cerrado", 0.25),

    /**
     * Caatinga - bioma semiárido do Nordeste.
     */
    CAATINGA("Caatinga", 0.30),

    /**
     * Pantanal - maior planície alagável do mundo.
     */
    PANTANAL("Pantanal", 0.20),

    /**
     * Amazônia - maior floresta tropical do mundo.
     */
    AMAZONIA("Amazônia", 0.10),

    /**
     * Pampa - campos sulinos.
     */
    PAMPA("Pampa", 0.20);

    private final String displayName;
    private final double fireRiskModifier;

    Biome(String displayName, double fireRiskModifier) {
        this.displayName = displayName;
        this.fireRiskModifier = fireRiskModifier;
    }

    /**
     * Retorna o nome de exibição do bioma.
     *
     * @return nome amigável em português
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna o modificador de risco de incêndio base do bioma.
     * Valores mais altos indicam maior susceptibilidade natural a incêndios.
     *
     * @return modificador de risco entre 0.0 e 1.0
     */
    public double getFireRiskModifier() {
        return fireRiskModifier;
    }

    /**
     * Verifica se o bioma tem alta susceptibilidade a incêndios.
     *
     * @return true se o modificador de risco for >= 0.25
     */
    public boolean isHighFireRisk() {
        return fireRiskModifier >= 0.25;
    }
}
