package com.suzano.core.integration;

import com.suzano.core.domain.environmental.EnvironmentalInfo;
import com.suzano.core.domain.fire.FireReport;
import com.suzano.core.domain.fire.Incident;
import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.organization.ForestUnit;
import com.suzano.core.domain.organization.Nucleus;
import com.suzano.core.domain.organization.ProductiveUnit;
import com.suzano.core.domain.resource.BaseStation;
import com.suzano.core.domain.resource.DynamicResourceCluster;
import com.suzano.core.domain.resource.Resource;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ReportSource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste de fluxo completo do ciclo de vida de uma ocorrência de incêndio.
 * Simula desde a criação da estrutura organizacional até a resolução da ocorrência.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
@DisplayName("Teste de Fluxo Completo - Ciclo de Vida de Ocorrência")
class IncidentLifecycleFlowTest {

    // Estrutura organizacional
    private ForestUnit forestUnitSP;
    private Nucleus nucleoRibeiraoPreto;
    private Nucleus nucleoAraraquara;
    private Farm fazendaSantaMaria;
    private Farm fazendaSaoJose;
    private ProductiveUnit talhao1;
    private ProductiveUnit talhao2;
    private ProductiveUnit talhao3;

    // Base e recursos
    private BaseStation baseOperacional;
    private List<Resource> brigadasDisponiveis;
    private List<Resource> caminhoesDisponiveis;
    private Resource aeronave;

    @BeforeEach
    void setUp() {
        criarEstruturaOrganizacional();
        criarBaseERecursos();
    }

    private void criarEstruturaOrganizacional() {
        // === FASE 1: Criar estrutura organizacional ===

        // Unidade Florestal - nivel estadual (SP)
        forestUnitSP = new ForestUnit(1, "UF São Paulo", "SP");
        forestUnitSP.setCenterLocation(new GeoPoint(-21.1775, -47.8103)); // Ribeirão Preto
        forestUnitSP.setTotalAreaHectares(50000.0);

        // Núcleos - divisões regionais
        nucleoRibeiraoPreto = new Nucleus(1, "Núcleo Ribeirão Preto");
        nucleoRibeiraoPreto.setCenterLocation(new GeoPoint(-21.1775, -47.8103));
        nucleoRibeiraoPreto.setCoverageRadiusKm(100.0);

        nucleoAraraquara = new Nucleus(2, "Núcleo Araraquara");
        nucleoAraraquara.setCenterLocation(new GeoPoint(-21.7945, -48.1756));
        nucleoAraraquara.setCoverageRadiusKm(80.0);

        forestUnitSP.addNucleus(nucleoRibeiraoPreto);
        forestUnitSP.addNucleus(nucleoAraraquara);

        // Fazendas
        fazendaSantaMaria = new Farm(1, "Fazenda Santa Maria");
        fazendaSantaMaria.setLocation(new GeoPoint(-21.2000, -47.8500));
        fazendaSantaMaria.setAreaHectares(5000.0);
        fazendaSantaMaria.setRegistrationCode("12.345.678/0001-90");

        fazendaSaoJose = new Farm(2, "Fazenda São José");
        fazendaSaoJose.setLocation(new GeoPoint(-21.1500, -47.7800));
        fazendaSaoJose.setAreaHectares(3500.0);
        fazendaSaoJose.setRegistrationCode("98.765.432/0001-10");

        nucleoRibeiraoPreto.addFarm(fazendaSantaMaria);
        nucleoRibeiraoPreto.addFarm(fazendaSaoJose);

        // Unidades Produtivas (Talhões)
        talhao1 = new ProductiveUnit(1, "Talhão A1");
        talhao1.setCode("SM-A1");
        talhao1.setLocation(new GeoPoint(-21.2050, -47.8550));
        talhao1.setAreaHectares(500.0);

        talhao2 = new ProductiveUnit(2, "Talhão A2");
        talhao2.setCode("SM-A2");
        talhao2.setLocation(new GeoPoint(-21.2100, -47.8600));
        talhao2.setAreaHectares(450.0);

        talhao3 = new ProductiveUnit(3, "Talhão B1");
        talhao3.setCode("SJ-B1");
        talhao3.setLocation(new GeoPoint(-21.1550, -47.7850));
        talhao3.setAreaHectares(600.0);

        fazendaSantaMaria.addProductiveUnit(talhao1);
        fazendaSantaMaria.addProductiveUnit(talhao2);
        fazendaSaoJose.addProductiveUnit(talhao3);
    }

    private void criarBaseERecursos() {
        // === FASE 2: Criar base operacional e recursos ===

        // Base operacional
        baseOperacional = new BaseStation("base-rp-01", new GeoPoint(-21.1800, -47.8200));
        baseOperacional.setName("Base Ribeirão Preto");

        // Brigadas terrestres
        brigadasDisponiveis = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Resource brigada = new Resource("brigada-" + i, ResourceType.UTILITY_VEHICLE);
            brigada.setName("Brigada " + i);
            brigada.setLocation(baseOperacional.getLocation());
            brigadasDisponiveis.add(brigada);
        }

        // Caminhões-pipa
        caminhoesDisponiveis = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            Resource caminhao = new Resource("caminhao-" + i, ResourceType.WATER_TRUCK);
            caminhao.setName("Caminhão-Pipa " + i);
            caminhao.setLocation(baseOperacional.getLocation());
            caminhoesDisponiveis.add(caminhao);
        }

        // Aeronave
        aeronave = new Resource("aeronave-1", ResourceType.AIRPLANE);
        aeronave.setName("Helicóptero Águia 1");
        aeronave.setLocation(baseOperacional.getLocation());
    }

    @Test
    @DisplayName("Fluxo completo: detecção → resposta → resolução de ocorrência")
    void fluxoCompletoOcorrencia() {
        // === VALIDAR ESTRUTURA ORGANIZACIONAL ===
        assertEquals(2, forestUnitSP.getNuclei().size());
        assertEquals(2, nucleoRibeiraoPreto.getFarms().size());
        assertEquals(2, fazendaSantaMaria.getProductiveUnits().size());
        assertEquals(forestUnitSP, nucleoRibeiraoPreto.getForestUnit());
        assertEquals(nucleoRibeiraoPreto, fazendaSantaMaria.getNucleus());
        assertEquals(fazendaSantaMaria, talhao1.getFarm());

        // === FASE 3: Detectar incêndio via satélite ===
        GeoPoint focoDetectado = new GeoPoint(-21.2055, -47.8555); // Próximo ao Talhão A1

        FireReport reporteSatelite = new FireReport("report-sat-001", ReportSource.SATELLITE, focoDetectado);
        assertFalse(reporteSatelite.isVerified());
        assertTrue(reporteSatelite.isAutomatedSource());

        // === FASE 4: Criar ocorrência ===
        Incident ocorrencia = new Incident(
            1,
            fazendaSantaMaria,
            focoDetectado,
            IncidentStatus.OPEN,
            2, // nível médio
            3.5 // fator de risco
        );

        assertEquals(IncidentStatus.OPEN, ocorrencia.getCurrentStatus());
        assertTrue(ocorrencia.isActive());
        assertNotNull(ocorrencia.getCreatedAt());
        assertNull(ocorrencia.getSolvedAt());

        // Adicionar reporte inicial
        ocorrencia.addReport(reporteSatelite);
        assertEquals(1, ocorrencia.getReports().size());
        assertEquals(ocorrencia, reporteSatelite.getIncident());

        // === FASE 5: Confirmação por torre de vigilância ===
        GeoPoint focoConfirmado = new GeoPoint(-21.2060, -47.8560);
        FireReport reporteTorre = new FireReport("report-torre-001", ReportSource.TOWER, focoConfirmado);
        reporteTorre.verify(); // Verificado visualmente
        reporteTorre.setNotes("Foco confirmado visualmente. Área de aproximadamente 2 hectares.");

        assertTrue(reporteTorre.isVerified());
        assertTrue(reporteTorre.isHumanSource());
        assertFalse(reporteTorre.getSource().requiresVerification()); // Torre tem alta confiança

        ocorrencia.addReport(reporteTorre);
        assertEquals(2, ocorrencia.getReports().size());

        // Centro deve ser recalculado como média dos reports
        double expectedLat = (focoDetectado.latitude() + focoConfirmado.latitude()) / 2;
        double expectedLon = (focoDetectado.longitude() + focoConfirmado.longitude()) / 2;
        assertEquals(expectedLat, ocorrencia.getCenterLocation().latitude(), 0.0001);
        assertEquals(expectedLon, ocorrencia.getCenterLocation().longitude(), 0.0001);

        // === FASE 6: Avaliar condições ambientais ===
        EnvironmentalInfo condicoesAtuais = new EnvironmentalInfo(
            LocalDate.now(),
            32.0,  // temperatura alta
            25.0,  // umidade baixa
            15.0,  // vento moderado
            3,     // 3 incêndios anteriores na região
            0.7,   // índice de manejo florestal bom
            12     // 12 dias sem chuva
        );

        // Condições indicam risco elevado
        assertTrue(condicoesAtuais.averageTemperatureCelsius() > 30);
        assertTrue(condicoesAtuais.averageHumidityPercent() < 40);
        assertTrue(condicoesAtuais.daysSinceLastRain() > 7);

        // === FASE 7: Definir demanda de recursos ===
        ocorrencia.setResourceDemand(ResourceType.UTILITY_VEHICLE, 2);
        ocorrencia.setResourceDemand(ResourceType.WATER_TRUCK, 1);
        ocorrencia.setResourceDemand(ResourceType.AIRPLANE, 1);

        assertEquals(2, ocorrencia.getResourceDemand(ResourceType.UTILITY_VEHICLE));
        assertEquals(1, ocorrencia.getResourceDemand(ResourceType.WATER_TRUCK));
        assertEquals(1, ocorrencia.getResourceDemand(ResourceType.AIRPLANE));
        assertEquals(4, ocorrencia.getTotalResourceDemand());

        // === FASE 8: Transição para aguardando operador ===
        ocorrencia.changeStatus(IncidentStatus.WAITING_OPERATOR);
        assertEquals(IncidentStatus.WAITING_OPERATOR, ocorrencia.getCurrentStatus());
        assertTrue(ocorrencia.getStatusHistory().containsKey(IncidentStatus.WAITING_OPERATOR));

        // === FASE 9: Verificar disponibilidade e tempo de resposta dos recursos ===
        GeoPoint destinoOcorrencia = ocorrencia.getCenterLocation();

        // Verificar brigadas
        for (Resource brigada : brigadasDisponiveis) {
            assertTrue(brigada.isAvailable());
            double tempoResposta = brigada.estimateResponseTimeMinutes(destinoOcorrencia);
            assertTrue(tempoResposta > 0);
        }

        // Verificar caminhões
        for (Resource caminhao : caminhoesDisponiveis) {
            assertTrue(caminhao.isAvailable());
            // Caminhões são mais rápidos que brigadas
            assertTrue(caminhao.getAverageSpeedKmh() > brigadasDisponiveis.get(0).getAverageSpeedKmh());
        }

        // Verificar aeronave
        assertTrue(aeronave.isAvailable());
        assertTrue(aeronave.getAverageSpeedKmh() > caminhoesDisponiveis.get(0).getAverageSpeedKmh());

        // === FASE 10: Simular agrupamento de recursos (DynamicResourceCluster) ===
        DynamicResourceCluster clusterBrigadas = new DynamicResourceCluster(
            "cluster-brigadas-rp",
            ResourceType.UTILITY_VEHICLE,
            baseOperacional.getLocation(),
            brigadasDisponiveis.size(),
            ResourceType.UTILITY_VEHICLE.getAverageSpeedKmh(),
            ResourceType.UTILITY_VEHICLE.getMobilizationTimeMinutes()
        );

        assertEquals(3, clusterBrigadas.getCapacity());
        assertTrue(clusterBrigadas.canReachWithin(destinoOcorrencia, 120)); // 2 horas

        // === FASE 11: Despachar recursos selecionados ===
        Resource brigada1 = brigadasDisponiveis.get(0);
        Resource brigada2 = brigadasDisponiveis.get(1);
        Resource caminhao1 = caminhoesDisponiveis.get(0);

        // Despachar brigadas
        brigada1.dispatch();
        brigada2.dispatch();
        assertEquals(OperationalStatus.DISPATCHED, brigada1.getStatus());
        assertEquals(OperationalStatus.DISPATCHED, brigada2.getStatus());
        assertFalse(brigada1.isAvailable());
        assertTrue(brigada1.isOperating());

        // Despachar caminhão
        caminhao1.dispatch();
        assertEquals(OperationalStatus.DISPATCHED, caminhao1.getStatus());

        // Despachar aeronave
        aeronave.dispatch();
        assertEquals(OperationalStatus.DISPATCHED, aeronave.getStatus());

        // Adicionar recursos à ocorrência
        ocorrencia.getAllocatedResources().add(brigada1);
        ocorrencia.getAllocatedResources().add(brigada2);
        ocorrencia.getAllocatedResources().add(caminhao1);
        ocorrencia.getAllocatedResources().add(aeronave);

        assertEquals(4, ocorrencia.getAllocatedResources().size());

        // === FASE 12: Iniciar resposta ===
        ocorrencia.setCurrentStatus(IncidentStatus.OPEN); // Reset para testar startResponse
        ocorrencia.startResponse();
        assertEquals(IncidentStatus.IN_PROGRESS, ocorrencia.getCurrentStatus());
        assertTrue(ocorrencia.isActive());

        // === FASE 13: Recursos chegam ao local ===
        brigada1.arriveOnSite();
        brigada2.arriveOnSite();
        caminhao1.arriveOnSite();
        aeronave.arriveOnSite();

        assertEquals(OperationalStatus.ON_SITE, brigada1.getStatus());
        assertEquals(OperationalStatus.ON_SITE, brigada2.getStatus());
        assertEquals(OperationalStatus.ON_SITE, caminhao1.getStatus());
        assertEquals(OperationalStatus.ON_SITE, aeronave.getStatus());

        for (Resource r : ocorrencia.getAllocatedResources()) {
            assertTrue(r.isOperating());
            assertFalse(r.isAvailable());
        }

        // === FASE 14: Combate em andamento - novo foco detectado ===
        GeoPoint novoFoco = new GeoPoint(-21.2070, -47.8570);
        FireReport reportePatrulha = new FireReport("report-patrulha-001", ReportSource.PATROL, novoFoco);
        reportePatrulha.verify();
        reportePatrulha.setNotes("Foco secundário identificado durante combate.");

        // Ainda pode adicionar reports pois está IN_PROGRESS
        assertTrue(ocorrencia.getCurrentStatus().canAddReports());
        ocorrencia.addReport(reportePatrulha);
        assertEquals(3, ocorrencia.getReports().size());

        // === FASE 15: Fogo controlado - recursos iniciam retorno ===
        brigada1.startReturn();
        brigada2.startReturn();
        caminhao1.startReturn();
        aeronave.startReturn();

        assertEquals(OperationalStatus.RETURNING, brigada1.getStatus());
        assertEquals(OperationalStatus.RETURNING, aeronave.getStatus());

        // Ainda estão operando (retornando)
        assertTrue(brigada1.isOperating());

        // === FASE 16: Recursos retornam à base ===
        brigada1.returnToBase();
        brigada2.returnToBase();
        caminhao1.returnToBase();
        aeronave.returnToBase();

        assertEquals(OperationalStatus.AVAILABLE, brigada1.getStatus());
        assertEquals(OperationalStatus.AVAILABLE, brigada2.getStatus());
        assertEquals(OperationalStatus.AVAILABLE, caminhao1.getStatus());
        assertEquals(OperationalStatus.AVAILABLE, aeronave.getStatus());

        // Todos disponíveis novamente
        for (Resource r : ocorrencia.getAllocatedResources()) {
            assertTrue(r.isAvailable());
            assertFalse(r.isOperating());
        }

        // === FASE 17: Finalizar ocorrência ===
        ocorrencia.changeStatus(IncidentStatus.SOLVED);
        assertEquals(IncidentStatus.SOLVED, ocorrencia.getCurrentStatus());
        assertFalse(ocorrencia.isActive());
        assertNotNull(ocorrencia.getSolvedAt());

        // Não pode mais adicionar reports
        assertFalse(ocorrencia.getCurrentStatus().canAddReports());

        // Verificar histórico de status
        // Nota: OPEN não é adicionado ao histórico no construtor porque changeStatus
        // só registra quando há transição (currentStatus != newStatus)
        assertTrue(ocorrencia.getStatusHistory().containsKey(IncidentStatus.IN_PROGRESS));
        assertTrue(ocorrencia.getStatusHistory().containsKey(IncidentStatus.SOLVED));

        // Verificar duração
        assertNotNull(ocorrencia.getDuration());
        assertTrue(ocorrencia.getDuration().toMillis() >= 0);

        // === VALIDAÇÕES FINAIS ===

        // Estrutura organizacional intacta
        assertEquals(2, forestUnitSP.getTotalFarmCount());
        assertEquals(3, forestUnitSP.getTotalProductiveUnitCount());

        // Todos os reports vinculados à ocorrência
        for (FireReport report : ocorrencia.getReports()) {
            assertEquals(ocorrencia, report.getIncident());
        }

        // Recursos disponíveis para próxima ocorrência
        assertTrue(brigadasDisponiveis.stream().allMatch(Resource::isAvailable));
        assertTrue(caminhoesDisponiveis.stream().allMatch(Resource::isAvailable));
        assertTrue(aeronave.isAvailable());
    }

    @Test
    @DisplayName("Fluxo: recurso entra em manutenção durante operação")
    void fluxoRecursoEmManutencao() {
        Resource brigada = brigadasDisponiveis.get(0);

        // Recurso disponível
        assertTrue(brigada.isAvailable());

        // Colocar em manutenção
        brigada.setMaintenance();
        assertEquals(OperationalStatus.MAINTENANCE, brigada.getStatus());
        assertTrue(brigada.isUnavailable());
        assertFalse(brigada.isAvailable());

        // Não pode ser despachado
        assertThrows(IllegalStateException.class, brigada::dispatch);

        // Voltar a ficar disponível
        brigada.setAvailable();
        assertTrue(brigada.isAvailable());

        // Agora pode ser despachado
        brigada.dispatch();
        assertEquals(OperationalStatus.DISPATCHED, brigada.getStatus());
    }

    @Test
    @DisplayName("Fluxo: recurso fora de serviço")
    void fluxoRecursoForaDeServico() {
        Resource caminhao = caminhoesDisponiveis.get(0);

        // Colocar fora de serviço
        caminhao.setOutOfService();
        assertEquals(OperationalStatus.OUT_OF_SERVICE, caminhao.getStatus());
        assertTrue(caminhao.isUnavailable());

        // Não pode ser despachado
        assertThrows(IllegalStateException.class, caminhao::dispatch);
    }

    @Test
    @DisplayName("Fluxo: transições de status inválidas")
    void fluxoTransicoesInvalidas() {
        // Criar ocorrência
        Incident ocorrencia = new Incident(
            99, fazendaSantaMaria,
            new GeoPoint(-21.2000, -47.8500),
            IncidentStatus.IN_PROGRESS, // Já em andamento
            1, 2.0
        );

        // Não pode iniciar resposta se já está em andamento
        assertThrows(IllegalStateException.class, ocorrencia::startResponse);

        // Recurso
        Resource brigada = new Resource(ResourceType.UTILITY_VEHICLE);

        // Não pode chegar no local sem estar despachado
        assertThrows(IllegalStateException.class, brigada::arriveOnSite);

        // Não pode retornar sem estar no local
        brigada.dispatch();
        assertThrows(IllegalStateException.class, brigada::startReturn);

        // Não pode voltar à base sem estar retornando
        brigada.arriveOnSite();
        assertThrows(IllegalStateException.class, brigada::returnToBase);
    }

    @Test
    @DisplayName("Fluxo: cálculo de distâncias e tempos")
    void fluxoCalculoDistanciasTempos() {
        // Base operacional
        GeoPoint localizacaoBase = baseOperacional.getLocation();

        // Ocorrência na Fazenda Santa Maria
        GeoPoint localizacaoOcorrencia = talhao1.getLocation();

        // Calcular distância
        double distancia = localizacaoBase.distanceTo(localizacaoOcorrencia);
        assertTrue(distancia > 0);
        assertTrue(distancia < 50); // Menos de 50km na mesma região

        // Tempo de resposta por tipo de recurso
        double tempoBrigada = ResourceType.UTILITY_VEHICLE.estimateTravelTimeMinutes(distancia);
        double tempoCaminhao = ResourceType.WATER_TRUCK.estimateTravelTimeMinutes(distancia);
        double tempoAeronave = ResourceType.AIRPLANE.estimateTravelTimeMinutes(distancia);

        // Para distâncias curtas (< 32km), o tempo de mobilização domina:
        // Aeronave: 30min mobilização, Caminhão: 10min, Brigada: 20min
        // Então caminhão pode ser mais rápido que aeronave em distâncias curtas
        // Brigada é sempre mais lenta que caminhão (mesma mobilização relativa, menor velocidade)
        assertTrue(tempoCaminhao < tempoBrigada);

        // Para distâncias maiores (> 32km), aeronave seria mais rápida
        double distanciaLonga = 100.0; // 100 km
        double tempoAeronaveDistante = ResourceType.AIRPLANE.estimateTravelTimeMinutes(distanciaLonga);
        double tempoCaminhaoDistante = ResourceType.WATER_TRUCK.estimateTravelTimeMinutes(distanciaLonga);
        assertTrue(tempoAeronaveDistante < tempoCaminhaoDistante);

        // Verificar se recursos podem chegar em tempo razoável
        assertTrue(ResourceType.AIRPLANE.canReachWithin(distancia, 60)); // 1 hora
        assertTrue(ResourceType.WATER_TRUCK.canReachWithin(distancia, 60)); // 1 hora
    }

    @Test
    @DisplayName("Fluxo: cobertura do núcleo")
    void fluxoCoberturaDoNucleo() {
        // Ponto dentro da cobertura do núcleo
        GeoPoint dentroCobertura = new GeoPoint(-21.2000, -47.8500);
        assertTrue(nucleoRibeiraoPreto.isWithinCoverage(dentroCobertura));

        // Ponto fora da cobertura (longe)
        GeoPoint foraCobertura = new GeoPoint(-23.5505, -46.6333); // São Paulo capital
        assertFalse(nucleoRibeiraoPreto.isWithinCoverage(foraCobertura));

        // Verificar distância entre fazendas
        double distanciaEntreFazendas = fazendaSantaMaria.distanceTo(fazendaSaoJose);
        assertTrue(distanciaEntreFazendas > 0);
        assertTrue(distanciaEntreFazendas < 20); // Fazendas próximas
    }

    @Test
    @DisplayName("Fluxo: múltiplas ocorrências simultâneas")
    void fluxoMultiplasOcorrencias() {
        // Ocorrência 1 - Fazenda Santa Maria
        Incident ocorrencia1 = new Incident(
            1, fazendaSantaMaria,
            talhao1.getLocation(),
            IncidentStatus.OPEN,
            2, 3.0
        );

        // Ocorrência 2 - Fazenda São José
        Incident ocorrencia2 = new Incident(
            2, fazendaSaoJose,
            talhao3.getLocation(),
            IncidentStatus.OPEN,
            3, 4.5
        );

        // Ambas ativas
        assertTrue(ocorrencia1.isActive());
        assertTrue(ocorrencia2.isActive());

        // Definir demandas
        ocorrencia1.setResourceDemand(ResourceType.UTILITY_VEHICLE, 1);
        ocorrencia1.setResourceDemand(ResourceType.WATER_TRUCK, 1);

        ocorrencia2.setResourceDemand(ResourceType.UTILITY_VEHICLE, 2);
        ocorrencia2.setResourceDemand(ResourceType.AIRPLANE, 1);

        // Total de recursos necessários
        int totalBrigadas = ocorrencia1.getResourceDemand(ResourceType.UTILITY_VEHICLE)
                         + ocorrencia2.getResourceDemand(ResourceType.UTILITY_VEHICLE);
        assertEquals(3, totalBrigadas);

        // Verificar se temos recursos suficientes
        assertEquals(3, brigadasDisponiveis.size()); // Exatamente o necessário

        // Alocar recursos para ocorrência 1
        Resource brigada1 = brigadasDisponiveis.get(0);
        Resource caminhao1 = caminhoesDisponiveis.get(0);

        brigada1.dispatch();
        caminhao1.dispatch();
        ocorrencia1.getAllocatedResources().add(brigada1);
        ocorrencia1.getAllocatedResources().add(caminhao1);
        ocorrencia1.startResponse();

        // Alocar recursos para ocorrência 2
        Resource brigada2 = brigadasDisponiveis.get(1);
        Resource brigada3 = brigadasDisponiveis.get(2);

        brigada2.dispatch();
        brigada3.dispatch();
        aeronave.dispatch();
        ocorrencia2.getAllocatedResources().add(brigada2);
        ocorrencia2.getAllocatedResources().add(brigada3);
        ocorrencia2.getAllocatedResources().add(aeronave);
        ocorrencia2.startResponse();

        // Ambas em andamento
        assertEquals(IncidentStatus.IN_PROGRESS, ocorrencia1.getCurrentStatus());
        assertEquals(IncidentStatus.IN_PROGRESS, ocorrencia2.getCurrentStatus());

        // Nenhum recurso disponível
        assertFalse(brigadasDisponiveis.stream().anyMatch(Resource::isAvailable));

        // Resolver ocorrência 1
        brigada1.arriveOnSite();
        caminhao1.arriveOnSite();
        brigada1.startReturn();
        caminhao1.startReturn();
        brigada1.returnToBase();
        caminhao1.returnToBase();
        ocorrencia1.changeStatus(IncidentStatus.SOLVED);

        // Recursos da ocorrência 1 disponíveis novamente
        assertTrue(brigada1.isAvailable());
        assertTrue(caminhao1.isAvailable());

        // Ocorrência 2 ainda em andamento
        assertTrue(ocorrencia2.isActive());
        assertFalse(ocorrencia1.isActive());
    }
}
