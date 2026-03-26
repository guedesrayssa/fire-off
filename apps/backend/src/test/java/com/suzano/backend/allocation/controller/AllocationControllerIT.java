package com.suzano.backend.allocation.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO;
import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO.ResourceQuantityDTO;
import com.suzano.core.enums.ResourceType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;


import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.repository.BaseStationRepository;
import com.suzano.backend.incident.dto.CreateIncidentRequestDTO;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.resource.dto.CreateResourceRequestDTO;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.auth.repository.UserRepository;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import com.suzano.backend.allocation.repository.AllocationSuggestionRepository;
import com.suzano.core.enums.ReportSource;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AllocationControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @Autowired
    private BaseStationRepository baseStationRepository;
    private static final org.locationtech.jts.geom.GeometryFactory GEOMETRY_FACTORY = new org.locationtech.jts.geom.GeometryFactory();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private AllocationDecisionRepository decisionRepository;
    @Autowired
    private AllocationSuggestionRepository suggestionRepository;

    @Test
    void integration_createIncidentResourceAndAllocateManual() throws Exception {
        // 1. Criar base diretamente no banco 
        org.locationtech.jts.geom.Point location = GEOMETRY_FACTORY.createPoint(new org.locationtech.jts.geom.Coordinate(-46.63, -23.55));
        java.util.UUID baseId = java.util.UUID.randomUUID();
        com.suzano.backend.base.entity.BaseStationEntity base = new com.suzano.backend.base.entity.BaseStationEntity(
            baseId,
            "Base Teste Integração",
            location,
            java.time.Instant.now()
        );
        baseStationRepository.save(base);

        // 2. Registrar usuário e obter JWT
        String email = "testuser@integration.com";
        String password = "testpass123";
        // Limpar incidentes e usuário de teste se já existirem
        userRepository.findByEmail(email).ifPresent(user -> {
            // Deletar resources associados aos incidentes do usuário antes de deletar os incidentes
            var incidents = incidentRepository.findAll().stream()
                .filter(incident -> incident.getCreatedBy() != null && incident.getCreatedBy().equals(user.getId()))
                .toList();
                for (var inc : incidents) {
                    // delete allocation decisions referencing this incident first
                    var decisions = decisionRepository.findByIncidentId(inc.getId());
                    if (!decisions.isEmpty()) {
                        decisionRepository.deleteAll(decisions);
                    }

                    var resources = resourceRepository.findByAssignedIncidentId(inc.getId());
                    if (!resources.isEmpty()) {
                        resourceRepository.deleteAll(resources);
                    }
                    incidentRepository.delete(inc);
                }
            userRepository.delete(user);
        });
        var registerRequest = new com.suzano.backend.auth.dto.RegisterRequestDTO(
            "Test User",
            email,
            password,
            com.suzano.core.enums.UserRole.OPERADOR
        );
        String registerResponse = mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        var userId = objectMapper.readTree(registerResponse).get("user").get("id").asText();
        String jwt = com.suzano.backend.test.util.AuthTestUtil.obtainAccessToken(mockMvc, objectMapper, email, password);

        // 3. Criar incidente (com header X-User-Id e Authorization)
        CreateIncidentRequestDTO incidentRequest = new CreateIncidentRequestDTO(
            -23.55, -46.63, List.of(ReportSource.SATELLITE), false
        );
        String incidentJson = mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", userId)
                .header("Authorization", "Bearer " + jwt)
                .content(objectMapper.writeValueAsString(incidentRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        UUID incidentId = objectMapper.readTree(incidentJson).get("id").traverse(objectMapper).readValueAs(UUID.class);

        // 4. Criar recurso
        CreateResourceRequestDTO resourceRequest = new CreateResourceRequestDTO(
            "Caminhao Teste", ResourceType.TRUCK, -23.55, -46.63, baseId
        );
        String resourceJson = mockMvc.perform(post("/api/resources")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + jwt)
                .content(objectMapper.writeValueAsString(resourceRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        // 5. Alocação manual
        AllocateManuallyRequestDTO allocationRequest = new AllocateManuallyRequestDTO(
            List.of(new ResourceQuantityDTO(ResourceType.TRUCK, 1))
        );
        mockMvc.perform(post("/api/incidents/" + incidentId + "/allocate")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + jwt)
            .header("X-User-Id", userId)
            .content(objectMapper.writeValueAsString(allocationRequest)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].resourceId").exists());
    }

        @Test
        void integration_acceptAllocationSuggestion() throws Exception {
        // criar base
        org.locationtech.jts.geom.Point location = GEOMETRY_FACTORY.createPoint(new org.locationtech.jts.geom.Coordinate(-46.64, -23.56));
        UUID baseId = UUID.randomUUID();
        com.suzano.backend.base.entity.BaseStationEntity base = new com.suzano.backend.base.entity.BaseStationEntity(
            baseId,
            "Base Sugestao",
            location,
            java.time.Instant.now()
        );
        baseStationRepository.save(base);

        // registrar usuario e obter JWT
        String email = "suggestion@integration.com";
        String password = "testpass123";
        // Limpar incidentes e usuario de teste se ja existirem
        userRepository.findByEmail(email).ifPresent(user -> {
            var incidents = incidentRepository.findAll().stream()
                .filter(incident -> incident.getCreatedBy() != null && incident.getCreatedBy().equals(user.getId()))
                .toList();
            for (var inc : incidents) {
                var decisions = decisionRepository.findByIncidentId(inc.getId());
                if (!decisions.isEmpty()) decisionRepository.deleteAll(decisions);

                var resources = resourceRepository.findByAssignedIncidentId(inc.getId());
                if (!resources.isEmpty()) resourceRepository.deleteAll(resources);

                incidentRepository.delete(inc);
            }
            userRepository.delete(user);
        });
        var registerRequest = new com.suzano.backend.auth.dto.RegisterRequestDTO("SugUser", email, password, com.suzano.core.enums.UserRole.OPERADOR);
        String registerResponse = mockMvc.perform(post("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(registerRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        String userId = objectMapper.readTree(registerResponse).get("user").get("id").asText();
        String jwt = com.suzano.backend.test.util.AuthTestUtil.obtainAccessToken(mockMvc, objectMapper, email, password);

        // criar incidente
        CreateIncidentRequestDTO incidentRequest = new CreateIncidentRequestDTO(-23.56, -46.64, List.of(ReportSource.SATELLITE), false);
        String incidentJson = mockMvc.perform(post("/api/incidents")
            .contentType(MediaType.APPLICATION_JSON)
            .header("X-User-Id", userId)
            .header("Authorization", "Bearer " + jwt)
            .content(objectMapper.writeValueAsString(incidentRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        UUID incidentId = objectMapper.readTree(incidentJson).get("id").traverse(objectMapper).readValueAs(UUID.class);

        // criar recurso disponivel
        CreateResourceRequestDTO resourceRequest = new CreateResourceRequestDTO("Veiculo Sugestao", ResourceType.TRUCK, -23.56, -46.64, baseId);
        String resourceJson = mockMvc.perform(post("/api/resources")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + jwt)
            .content(objectMapper.writeValueAsString(resourceRequest)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        // criar sugestao diretamente no repositorio (simula algoritmo)
        com.suzano.backend.allocation.entity.AllocationSuggestionEntity suggestion = new com.suzano.backend.allocation.entity.AllocationSuggestionEntity();
        suggestion.setIncident(incidentRepository.findById(incidentId).orElseThrow());
        suggestion.setResourceType(ResourceType.TRUCK);
        suggestion.setSuggestedQuantity(1);
        suggestion.setAlgorithm(com.suzano.core.enums.AlgorithmType.OR_TOOLS);
        suggestion.setCreatedAt(java.time.Instant.now());
        suggestionRepository.save(suggestion);

        // listar sugestoes e aceitar a primeira
        String suggestionsJson = mockMvc.perform(get("/api/incidents/" + incidentId + "/suggestions")
            .header("Authorization", "Bearer " + jwt))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        UUID suggestionId = objectMapper.readTree(suggestionsJson).get(0).get("id").traverse(objectMapper).readValueAs(UUID.class);

        var acceptReq = new com.suzano.backend.allocation.dto.AcceptAllocationRequestDTO(suggestionId);
        mockMvc.perform(post("/api/incidents/" + incidentId + "/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Authorization", "Bearer " + jwt)
            .header("X-User-Id", userId)
            .content(objectMapper.writeValueAsString(acceptReq)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$[0].resourceId").exists());
        }
}
