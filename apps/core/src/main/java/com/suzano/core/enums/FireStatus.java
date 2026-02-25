package com.suzano.core.enums;

/**
 * Status do ciclo de vida de um foco de incêndio.
 * Representa a progressão desde a detecção inicial até a extinção final.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum FireStatus {
    /**
     * Foco foi detectado mas ainda não confirmado por pessoal em campo.
     */
    DETECTED("Detectado", "Foco detectado, aguardando confirmação"),

    /**
     * Foco foi confirmado por pessoal em campo ou sensores.
     */
    CONFIRMED("Confirmado", "Foco confirmado, alocando recursos"),

    /**
     * Operações de combate ao incêndio estão em andamento.
     */
    IN_RESPONSE("Em Atendimento", "Operações de combate em andamento"),

    /**
     * Fogo está sob controle mas ainda não totalmente extinto.
     */
    CONTROLLED("Controlado", "Foco contido, monitoramento em andamento"),

    /**
     * Fogo foi completamente extinto.
     */
    EXTINGUISHED("Extinto", "Foco completamente extinto");

    private final String displayName;
    private final String description;

    FireStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Retorna o nome de exibição do status.
     *
     * @return nome amigável em português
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
     * Verifica se este status representa um foco ativo (ainda não extinto).
     *
     * @return true se o foco ainda está ativo
     */
    public boolean isActive() {
        return this != EXTINGUISHED;
    }

    /**
     * Verifica se este status requer alocação imediata de recursos.
     *
     * @return true se recursos são necessários
     */
    public boolean requiresResources() {
        return this == DETECTED || this == CONFIRMED || this == IN_RESPONSE;
    }

    /**
     * Retorna o próximo status lógico na progressão.
     *
     * @return o próximo status, ou null se já estiver no status final
     */
    public FireStatus next() {
        return switch (this) {
            case DETECTED -> CONFIRMED;
            case CONFIRMED -> IN_RESPONSE;
            case IN_RESPONSE -> CONTROLLED;
            case CONTROLLED -> EXTINGUISHED;
            case EXTINGUISHED -> null;
        };
    }
}
