package com.suzano.core.enums;

/**
 * Status de uma ocorrência (Incident) que pode conter múltiplos focos de incêndio.
 * Representa o estado atual do incidente no ciclo de atendimento.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public enum IncidentStatus {
    /**
     * Ocorrência foi aberta, mas a resposta ainda não começou.
     */
    OPEN("Aberta", "Ocorrência registrada, aguardando atendimento"),

    /**
     * Aguardando designação de equipe de resposta.
     */
    WAITING_OPERATOR("Aguardando Operador", "Recursos selecionados, aguardando designação de equipe pelo operador"),

    /**
     * Operações de resposta estão em andamento.
     */
    IN_PROGRESS("Em Andamento", "Operações de resposta ativas"),

    /**
     * Todos os focos foram controlados/extintos.
     */
    SOLVED("Resolvida", "Todos os focos controlados, limpeza em andamento");

    private final String displayName;
    private final String description;

    IncidentStatus(String displayName, String description) {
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
     * Verifica se este status representa uma ocorrência ativa.
     * Considera WAITING_OPERATOR como ativo pois ainda aguarda alocação.
     *
     * @return true se a ocorrência está ativa (não resolvida)
     */
    public boolean isActive() {
        return this != SOLVED;
    }

    /**
     * Verifica se este status permite adicionar novos focos.
     *
     * @return true se novos focos podem ser adicionados
     */
    public boolean canAddReports() {
        return this == OPEN || this == IN_PROGRESS;
    }

    /**
     * Retorna o próximo status lógico na progressão.
     *
     * @return o próximo status, ou null se já estiver no status final
     */
    public IncidentStatus next() {
        return switch (this) {
            case OPEN -> WAITING_OPERATOR;
            case WAITING_OPERATOR -> IN_PROGRESS;
            case IN_PROGRESS, SOLVED -> SOLVED;
        };
    }
}
