package com.suzano.core.enums;

/**
 * Status operacional de um recurso de combate a incêndio.
 * Representa o estado atual do recurso no ciclo de operação.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum OperationalStatus {

    /**
     * Disponível para despacho.
     */
    AVAILABLE("Disponível", "Recurso pronto para ser despachado"),

    /**
     * Em trânsito para ocorrência.
     */
    DISPATCHED("Despachado", "Em deslocamento para o local da ocorrência"),

    /**
     * Em operação no local.
     */
    ON_SITE("No Local", "Atuando no combate ao incêndio"),

    /**
     * Retornando à base.
     */
    RETURNING("Retornando", "Em deslocamento de volta à base"),

    /**
     * Em manutenção.
     */
    MAINTENANCE("Em Manutenção", "Indisponível devido a manutenção programada ou corretiva"),

    /**
     * Fora de serviço.
     */
    OUT_OF_SERVICE("Fora de Serviço", "Indisponível por tempo indeterminado");

    private final String displayName;
    private final String description;

    OperationalStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Retorna o nome de exibição do status.
     *
     * @return nome amigável para exibição
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retorna a descrição detalhada do status.
     *
     * @return descrição do status
     */
    public String getDescription() {
        return description;
    }

    /**
     * Verifica se o recurso está disponível para novas alocações.
     *
     * @return true se o recurso pode ser despachado
     */
    public boolean isAvailableForDispatch() {
        return this == AVAILABLE;
    }

    /**
     * Verifica se o recurso está em operação ativa.
     *
     * @return true se está despachado, no local ou retornando
     */
    public boolean isOperating() {
        return this == DISPATCHED || this == ON_SITE || this == RETURNING;
    }

    /**
     * Verifica se o recurso está indisponível.
     *
     * @return true se está em manutenção ou fora de serviço
     */
    public boolean isUnavailable() {
        return this == MAINTENANCE || this == OUT_OF_SERVICE;
    }
}
