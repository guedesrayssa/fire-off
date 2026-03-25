package com.suzano.backend.incident.event;

import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.risk.RiskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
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

    public IncidentRiskCalculationListener(
            RiskService riskService,
            IncidentRepository incidentRepository
    ) {
        this.riskService = riskService;
        this.incidentRepository = incidentRepository;
    }

    /**
     * Processa o evento de criacao de incidente de forma assincrona.
     * <p>
     * Calcula o risco baseado na localizacao e atualiza o incidente.
     *
     * @param event evento contendo dados do incidente criado
     */
    @Async
    @EventListener
    @Transactional
    public void handleIncidentCreated(IncidentCreatedEvent event) {
        log.info("Iniciando calculo de risco async para incidente {}", event.incidentId());

        try {
            RiskService.RiskResult risk = riskService.calculateRisk(event.latitude(), event.longitude());

            incidentRepository.findById(event.incidentId()).ifPresentOrElse(
                    incident -> {
                        incident.setRiskFactor(risk.riskFactor());
                        incident.setLevel(risk.level());
                        incidentRepository.save(incident);
                        log.info("Risco calculado para incidente {}: FWI={}, riskFactor={}, level={}",
                                event.incidentId(), risk.rawFwi(), risk.riskFactor(), risk.level());
                    },
                    () -> log.warn("Incidente {} nao encontrado para atualizar risco", event.incidentId())
            );
        } catch (Exception e) {
            log.error("Erro ao calcular risco para incidente {}: {}", event.incidentId(), e.getMessage(), e);
        }
    }
}
