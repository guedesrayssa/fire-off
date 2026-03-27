package com.suzano.backend.resource.service;

import com.suzano.backend.resource.dto.CreateResourceRequestDTO;
import com.suzano.backend.resource.dto.ResourceResponseDTO;
import com.suzano.backend.resource.dto.UpdateResourceStatusDTO;
import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ResourceService")
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private ResourceService resourceService;

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    private ResourceEntity createTestResource(UUID id, OperationalStatus status) throws Exception {
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(-23.5505, -46.6333));
        UUID baseStationId = UUID.randomUUID();
        ResourceEntity resource = new ResourceEntity(
                "Test Resource",
                ResourceType.WATER_TRUCK,
                location,
                baseStationId
        );

        // Use reflection to set ID
        Field idField = ResourceEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(resource, id);

        // Use reflection to set status
        Field statusField = ResourceEntity.class.getDeclaredField("status");
        statusField.setAccessible(true);
        statusField.set(resource, status);

        return resource;
    }

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("should return all resources")
        void shouldReturnAllResources() throws Exception {
            // Given
            ResourceEntity resource1 = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            ResourceEntity resource2 = createTestResource(UUID.randomUUID(), OperationalStatus.DISPATCHED);
            when(resourceRepository.findAll()).thenReturn(List.of(resource1, resource2));

            // When
            List<ResourceResponseDTO> result = resourceService.findAll();

            // Then
            assertThat(result).hasSize(2);
            verify(resourceRepository).findAll();
        }

        @Test
        @DisplayName("should return empty list when no resources exist")
        void shouldReturnEmptyListWhenNoResourcesExist() {
            // Given
            when(resourceRepository.findAll()).thenReturn(List.of());

            // When
            List<ResourceResponseDTO> result = resourceService.findAll();

            // Then
            assertThat(result).isEmpty();
            verify(resourceRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("should return resource when found")
        void shouldReturnResourceWhenFound() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.AVAILABLE);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));

            // When
            ResourceResponseDTO result = resourceService.findById(id);

            // Then
            assertThat(result.id()).isEqualTo(id);
            assertThat(result.type()).isEqualTo(ResourceType.WATER_TRUCK);
            assertThat(result.name()).isEqualTo("Test Resource");
            assertThat(result.status()).isEqualTo(OperationalStatus.AVAILABLE);
            verify(resourceRepository).findById(id);
        }

        @Test
        @DisplayName("should throw NotFoundException when resource not found")
        void shouldThrowNotFoundExceptionWhenResourceNotFound() {
            // Given
            UUID id = UUID.randomUUID();
            when(resourceRepository.findById(id)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> resourceService.findById(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Resource not found");
            verify(resourceRepository).findById(id);
        }
    }

    @Nested
    @DisplayName("findByBaseStation()")
    class FindByBaseStationTests {

        @Test
        @DisplayName("should return resources for base station")
        void shouldReturnResourcesForBaseStation() throws Exception {
            // Given
            UUID baseStationId = UUID.randomUUID();
            ResourceEntity resource1 = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            ResourceEntity resource2 = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            when(resourceRepository.findByBaseStationId(baseStationId)).thenReturn(List.of(resource1, resource2));

            // When
            List<ResourceResponseDTO> result = resourceService.findByBaseStation(baseStationId);

            // Then
            assertThat(result).hasSize(2);
            verify(resourceRepository).findByBaseStationId(baseStationId);
        }

        @Test
        @DisplayName("should return empty list when no resources at base station")
        void shouldReturnEmptyListWhenNoResourcesAtBaseStation() {
            // Given
            UUID baseStationId = UUID.randomUUID();
            when(resourceRepository.findByBaseStationId(baseStationId)).thenReturn(List.of());

            // When
            List<ResourceResponseDTO> result = resourceService.findByBaseStation(baseStationId);

            // Then
            assertThat(result).isEmpty();
            verify(resourceRepository).findByBaseStationId(baseStationId);
        }
    }

    @Nested
    @DisplayName("findAvailable()")
    class FindAvailableTests {

        @Test
        @DisplayName("should return only available resources")
        void shouldReturnOnlyAvailableResources() throws Exception {
            // Given
            ResourceEntity resource1 = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            ResourceEntity resource2 = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            when(resourceRepository.findByStatus(OperationalStatus.AVAILABLE))
                    .thenReturn(List.of(resource1, resource2));

            // When
            List<ResourceResponseDTO> result = resourceService.findAvailable();

            // Then
            assertThat(result).hasSize(2);
            assertThat(result).allMatch(dto -> dto.status() == OperationalStatus.AVAILABLE);
            verify(resourceRepository).findByStatus(OperationalStatus.AVAILABLE);
        }

        @Test
        @DisplayName("should return empty list when no available resources")
        void shouldReturnEmptyListWhenNoAvailableResources() {
            // Given
            when(resourceRepository.findByStatus(OperationalStatus.AVAILABLE)).thenReturn(List.of());

            // When
            List<ResourceResponseDTO> result = resourceService.findAvailable();

            // Then
            assertThat(result).isEmpty();
            verify(resourceRepository).findByStatus(OperationalStatus.AVAILABLE);
        }
    }

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("should create resource with valid data")
        void shouldCreateResourceWithValidData() throws Exception {
            // Given
            UUID baseStationId = UUID.randomUUID();
            CreateResourceRequestDTO dto = new CreateResourceRequestDTO(
                    "WTR-001",
                    ResourceType.WATER_TRUCK,
                    -23.5505,
                    -46.6333,
                    baseStationId
            );
            ResourceEntity savedResource = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(savedResource);

            // When
            ResourceResponseDTO result = resourceService.create(dto);

            // Then
            assertThat(result.id()).isNotNull();
            assertThat(result.type()).isEqualTo(ResourceType.WATER_TRUCK);
            assertThat(result.name()).isEqualTo("Test Resource");
            assertThat(result.status()).isEqualTo(OperationalStatus.AVAILABLE);
            verify(resourceRepository).save(any(ResourceEntity.class));
        }

        @Test
        @DisplayName("should create resource with base station")
        void shouldCreateResourceWithBaseStation() throws Exception {
            // Given
            UUID baseStationId = UUID.randomUUID();
            CreateResourceRequestDTO dto = new CreateResourceRequestDTO(
                    "FBR-001",
                    ResourceType.UTILITY_VEHICLE,
                    -23.5505,
                    -46.6333,
                    baseStationId
            );
            ResourceEntity savedResource = createTestResource(UUID.randomUUID(), OperationalStatus.AVAILABLE);
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(savedResource);

            // When
            ResourceResponseDTO result = resourceService.create(dto);

            // Then
            assertThat(result.id()).isNotNull();
            verify(resourceRepository).save(any(ResourceEntity.class));
        }
    }

    @Nested
    @DisplayName("updateStatus()")
    class UpdateStatusTests {

        @Test
        @DisplayName("should update status with valid transition")
        void shouldUpdateStatusWithValidTransition() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.AVAILABLE);
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.DISPATCHED, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(resource);

            // When
            ResourceResponseDTO result = resourceService.updateStatus(id, dto);

            // Then
            assertThat(result.status()).isEqualTo(OperationalStatus.DISPATCHED);
            verify(resourceRepository).findById(id);
            verify(resourceRepository).save(resource);
        }

        @Test
        @DisplayName("should reject invalid transition without force")
        void shouldRejectInvalidTransitionWithoutForce() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.AVAILABLE);
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.ON_SITE, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));

            // When & Then
            assertThatThrownBy(() -> resourceService.updateStatus(id, dto))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Invalid status transition");
            verify(resourceRepository).findById(id);
            verify(resourceRepository, never()).save(any());
        }

        @Test
        @DisplayName("should allow any transition with force")
        void shouldAllowAnyTransitionWithForce() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.AVAILABLE);
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.ON_SITE, true);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(resource);

            // When
            ResourceResponseDTO result = resourceService.updateStatus(id, dto);

            // Then
            assertThat(result.status()).isEqualTo(OperationalStatus.ON_SITE);
            verify(resourceRepository).findById(id);
            verify(resourceRepository).save(resource);
        }

        @Test
        @DisplayName("should allow transition to MAINTENANCE from any state")
        void shouldAllowTransitionToMaintenanceFromAnyState() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.ON_SITE);
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.MAINTENANCE, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(resource);

            // When
            ResourceResponseDTO result = resourceService.updateStatus(id, dto);

            // Then
            assertThat(result.status()).isEqualTo(OperationalStatus.MAINTENANCE);
            verify(resourceRepository).findById(id);
            verify(resourceRepository).save(resource);
        }

        @Test
        @DisplayName("should allow transition to OUT_OF_SERVICE from any state")
        void shouldAllowTransitionToOutOfServiceFromAnyState() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.DISPATCHED);
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.OUT_OF_SERVICE, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(resource);

            // When
            ResourceResponseDTO result = resourceService.updateStatus(id, dto);

            // Then
            assertThat(result.status()).isEqualTo(OperationalStatus.OUT_OF_SERVICE);
            verify(resourceRepository).findById(id);
            verify(resourceRepository).save(resource);
        }

        @Test
        @DisplayName("should update lastStatusChange on transition")
        void shouldUpdateLastStatusChangeOnTransition() throws Exception {
            // Given
            UUID id = UUID.randomUUID();
            ResourceEntity resource = createTestResource(id, OperationalStatus.AVAILABLE);
            Instant beforeUpdate = Instant.now();
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.DISPATCHED, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.of(resource));
            when(resourceRepository.save(any(ResourceEntity.class))).thenReturn(resource);

            // When
            resourceService.updateStatus(id, dto);

            // Then
            assertThat(resource.getLastStatusChange()).isNotNull();
            assertThat(resource.getLastStatusChange()).isAfterOrEqualTo(beforeUpdate);
            verify(resourceRepository).save(resource);
        }

        @Test
        @DisplayName("should throw NotFoundException when resource not found")
        void shouldThrowNotFoundExceptionWhenResourceNotFound() {
            // Given
            UUID id = UUID.randomUUID();
            UpdateResourceStatusDTO dto = new UpdateResourceStatusDTO(OperationalStatus.DISPATCHED, false);
            when(resourceRepository.findById(id)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> resourceService.updateStatus(id, dto))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Resource not found");
            verify(resourceRepository).findById(id);
            verify(resourceRepository, never()).save(any());
        }
    }
}
