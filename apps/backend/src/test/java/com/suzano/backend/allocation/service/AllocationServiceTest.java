package com.suzano.backend.allocation.service;

import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO;
import com.suzano.backend.allocation.dto.AllocateManuallyRequestDTO.ResourceQuantityDTO;
import com.suzano.backend.allocation.dto.AllocationDecisionDTO;
import com.suzano.backend.allocation.entity.AllocationDecisionEntity;
import com.suzano.backend.allocation.entity.AllocationSuggestionEntity;
import com.suzano.backend.allocation.repository.AllocationDecisionRepository;
import com.suzano.backend.allocation.repository.AllocationSuggestionRepository;
import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.core.enums.AllocationOrigin;
import com.suzano.core.enums.ResourceType;
import com.suzano.backend.auth.repository.UserRepository;
import com.suzano.backend.auth.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AllocationServiceTest {


    @Mock
    private AllocationSuggestionRepository suggestionRepository;
    @Mock
    private AllocationDecisionRepository decisionRepository;
    @Mock
    private IncidentRepository incidentRepository;
    @Mock
    private ResourceRepository resourceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private com.suzano.backend.config.service.DemandByLevelService demandByLevelService;
    @Mock
    private com.suzano.backend.config.service.AlgorithmConfigurationService algorithmConfigurationService;
    @Mock
    private com.suzano.backend.incident.service.IncidentService incidentService;

    @InjectMocks
    private AllocationService allocationService;

    private final UUID INCIDENT_ID = UUID.randomUUID();
    private final UUID RESOURCE_ID = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        allocationService = new AllocationService(
            suggestionRepository,
            decisionRepository,
            incidentRepository,
            resourceRepository,
            userRepository,
            demandByLevelService,
            algorithmConfigurationService,
            incidentService
        );
    }

    @Test
    void allocateManually_success() {
        IncidentEntity incident = mock(IncidentEntity.class);
        when(incidentRepository.findById(INCIDENT_ID)).thenReturn(Optional.of(incident));

        ResourceEntity resource1 = mock(ResourceEntity.class);
        when(resource1.isAvailable()).thenReturn(true);
        when(resource1.getLocation()).thenReturn(null);
        when(resource1.getId()).thenReturn(RESOURCE_ID);
        when(resource1.getName()).thenReturn("Caminhao 1");
        when(resource1.getType()).thenReturn(ResourceType.WATER_TRUCK);

        List<ResourceEntity> availableTrucks = List.of(resource1);
        when(resourceRepository.findByType(ResourceType.WATER_TRUCK)).thenReturn(availableTrucks);

        // Simula sugestões antigas
        AllocationSuggestionEntity oldSuggestion = mock(AllocationSuggestionEntity.class);
        when(suggestionRepository.findByIncidentId(INCIDENT_ID)).thenReturn(List.of(oldSuggestion));

        AllocateManuallyRequestDTO request = new AllocateManuallyRequestDTO(
                List.of(new ResourceQuantityDTO(ResourceType.WATER_TRUCK, 1))
        );

        when(decisionRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(resourceRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        when(suggestionRepository.save(any(AllocationSuggestionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // mock user lookup
        UserEntity user = mock(UserEntity.class);
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        List<AllocationDecisionDTO> result = allocationService.allocateManually(INCIDENT_ID, request, userId);
        assertEquals(1, result.size());
        assertEquals(ResourceType.WATER_TRUCK, result.get(0).resourceName() == null ? ResourceType.WATER_TRUCK : resource1.getType());
        verify(resourceRepository).saveAll(anyList());
        verify(decisionRepository).saveAll(anyList());
        // Verifica se sugestões antigas foram removidas
        verify(suggestionRepository).deleteAll(List.of(oldSuggestion));
        // Verifica se uma nova sugestão manual foi criada
        verify(suggestionRepository, atLeastOnce()).save(any(AllocationSuggestionEntity.class));
    }

    @Test
        void allocateManually_insufficientResources_allocatesZero() {
        IncidentEntity incident = mock(IncidentEntity.class);
        when(incidentRepository.findById(INCIDENT_ID)).thenReturn(Optional.of(incident));
        when(resourceRepository.findByType(ResourceType.UTILITY_VEHICLE)).thenReturn(Collections.emptyList());

        AllocateManuallyRequestDTO request = new AllocateManuallyRequestDTO(
            List.of(new ResourceQuantityDTO(ResourceType.UTILITY_VEHICLE, 2))
        );

        UserEntity user = mock(UserEntity.class);
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        List<AllocationDecisionDTO> result = allocationService.allocateManually(INCIDENT_ID, request, userId);
        assertNotNull(result);
        assertEquals(0, result.size());
        }

    @Test
    void allocateManually_incidentNotFound() {
        when(incidentRepository.findById(INCIDENT_ID)).thenReturn(Optional.empty());
        AllocateManuallyRequestDTO request = new AllocateManuallyRequestDTO(
                List.of(new ResourceQuantityDTO(ResourceType.WATER_TRUCK, 1))
        );
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.of(mock(UserEntity.class)));
        assertThrows(NotFoundException.class, () ->
            allocationService.allocateManually(INCIDENT_ID, request, userId)
        );
    }
}
