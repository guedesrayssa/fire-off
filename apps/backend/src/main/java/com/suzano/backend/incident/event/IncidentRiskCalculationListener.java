package com.suzano.backend.incident.event;

import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.risk.RiskService;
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
    private final com.suzano.backend.allocation.service.AllocationService allocationService;

    public IncidentRiskCalculationListener(
            RiskService riskService,
            IncidentRepository incidentRepository,
            com.suzano.backend.allocation.service.AllocationService allocationService
    ) {
        this.riskService = riskService;
        this.incidentRepository = incidentRepository;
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
                        // Trigger allocation suggestions after risk is saved
                        allocationService.generateSuggestionsForIncident(incident.getId());
                        log.info("Sugestões geradas para incidente {}", incident.getId());

                        // Update status to WAITING_OPERATOR after suggestions are generated
                        if (incident.getStatus() == com.suzano.core.enums.IncidentStatus.OPEN) {
                            incident.setStatus(com.suzano.core.enums.IncidentStatus.WAITING_OPERATOR);
                            incidentRepository.save(incident);
                            log.info("Status do incidente {} atualizado para WAITING_OPERATOR", incident.getId());
                        }
                    },
                    () -> log.warn("Incidente {} nao encontrado para atualizar risco", event.incidentId())
            );
        } catch (Exception e) {
            log.error("Erro ao calcular risco para incidente {}: {}", event.incidentId(), e.getMessage(), e);
            throw e;
        }
    }
}
