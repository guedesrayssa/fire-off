package com.suzano.backend.incident.event;

import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.incident.service.IncidentService;
import com.suzano.backend.risk.RiskService;
import com.suzano.core.enums.IncidentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Listener que processa eventos de criacao de incidentes de forma assincrona.
 * <p>
 * Responsavel por calcular o risco (FWI) do incidente usando dados meteorologicos
 * da API OpenWeather e atualizar o incidente com os valores calculados.
 */
@Component
public class IncidentRiskCalculationListener {

    private static final Logger log = LoggerFactory.getLogger(IncidentRiskCalculationListener.class);

    private final RiskService riskService;
    private final IncidentRepository incidentRepository;
    private final IncidentService incidentService;
    private final com.suzano.backend.allocation.service.AllocationService allocationService;

    public IncidentRiskCalculationListener(
            RiskService riskService,
            IncidentRepository incidentRepository,
            IncidentService incidentService,
            com.suzano.backend.allocation.service.AllocationService allocationService
    ) {
        this.riskService = riskService;
        this.incidentRepository = incidentRepository;
        this.incidentService = incidentService;
        this.allocationService = allocationService;
    }

    /**
     * Processa o evento de criacao de incidente de forma assincrona.
     * <p>
     * Calcula o risco baseado na localizacao e atualiza o incidente.
     *
     * @param event evento contendo dados do incidente criado
     */
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleIncidentCreated(IncidentCreatedEvent event) {
        log.info("Iniciando calculo de risco async para incidente {}", event.incidentId());
        try {
            RiskService.RiskResult risk = riskService.calculateRisk(event.latitude(), event.longitude());

            incidentRepository.findById(event.incidentId()).ifPresentOrElse(
                    incident -> {
                        incident.setRiskFactor(risk.fwi());
                        incident.setLevel(risk.level());
                        incidentRepository.save(incident);
                        log.info("Risco calculado para incidente {}: FWI={}, level={}",
                                event.incidentId(), risk.fwi(), risk.level());
                        // Update status to WAITING_OPERATOR before generating suggestions
                        if (incident.getStatus() == IncidentStatus.OPEN) {
                            incidentService.updateStatus(incident.getId(), IncidentStatus.WAITING_OPERATOR);
                            log.info("Status do incidente {} atualizado para WAITING_OPERATOR", incident.getId());
                        }

                        // Trigger allocation suggestions for ALL pending incidents (global optimization)
                        allocationService.generateSuggestionsForAllPending();
                        log.info("Sugestões globais recalculadas (incluindo incidente {})", incident.getId());
                    },
                    () -> log.warn("Incidente {} nao encontrado para atualizar risco", event.incidentId())
            );
        } catch (Exception e) {
            log.error("Erro ao calcular risco para incidente {}: {}", event.incidentId(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Processa o evento de resolucao de incidente.
     * <p>
     * Libera todos os recursos alocados ao incidente, tornando-os disponiveis novamente.
     *
     * @param event evento contendo o ID do incidente resolvido
     */
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleIncidentSolved(IncidentSolvedEvent event) {
        log.info("Processando resolucao do incidente {}, liberando recursos alocados", event.incidentId());
        try {
            int releasedCount = allocationService.releaseResourcesForIncident(event.incidentId());
            log.info("Incidente {} resolvido: {} recursos liberados", event.incidentId(), releasedCount);
        } catch (Exception e) {
            log.error("Erro ao liberar recursos do incidente {}: {}", event.incidentId(), e.getMessage(), e);
            throw e;
        }
    }
}
