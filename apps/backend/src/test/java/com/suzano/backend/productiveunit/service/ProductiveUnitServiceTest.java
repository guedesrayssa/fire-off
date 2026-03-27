package com.suzano.backend.productiveunit.service;

import com.suzano.backend.productiveunit.dto.CreateProductiveUnitRequestDTO;
import com.suzano.backend.productiveunit.dto.ProductiveUnitResponseDTO;
import com.suzano.backend.productiveunit.entity.ProductiveUnitEntity;
import com.suzano.backend.productiveunit.repository.ProductiveUnitRepository;
import com.suzano.backend.shared.exception.NotFoundException;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductiveUnitService")
class ProductiveUnitServiceTest {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    @Mock
    private ProductiveUnitRepository productiveUnitRepository;

    @InjectMocks
    private ProductiveUnitService productiveUnitService;

    private ProductiveUnitEntity createTestEntity(UUID id, String code) throws Exception {
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(-46.6333, -23.5505));
        ProductiveUnitEntity entity = new ProductiveUnitEntity("Fazenda Sao Joao", code, location, 1500.5);

        Field idField = ProductiveUnitEntity.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(entity, id);

        Field createdAtField = ProductiveUnitEntity.class.getDeclaredField("createdAt");
        createdAtField.setAccessible(true);
        createdAtField.set(entity, Instant.parse("2025-03-19T10:30:00Z"));

        return entity;
    }

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("should return all productive units")
        void shouldReturnAllProductiveUnits() throws Exception {
            ProductiveUnitEntity entity1 = createTestEntity(UUID.randomUUID(), "FSJ-001");
            ProductiveUnitEntity entity2 = createTestEntity(UUID.randomUUID(), "FSJ-002");
            when(productiveUnitRepository.findAll()).thenReturn(List.of(entity1, entity2));

            List<ProductiveUnitResponseDTO> result = productiveUnitService.findAll();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(ProductiveUnitResponseDTO::code)
                    .containsExactly("FSJ-001", "FSJ-002");
            verify(productiveUnitRepository).findAll();
        }

        @Test
        @DisplayName("should return empty list when no productive units exist")
        void shouldReturnEmptyListWhenNoProductiveUnitsExist() {
            when(productiveUnitRepository.findAll()).thenReturn(List.of());

            List<ProductiveUnitResponseDTO> result = productiveUnitService.findAll();

            assertThat(result).isEmpty();
            verify(productiveUnitRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("should return productive unit when found")
        void shouldReturnProductiveUnitWhenFound() throws Exception {
            UUID id = UUID.randomUUID();
            ProductiveUnitEntity entity = createTestEntity(id, "FSJ-001");
            when(productiveUnitRepository.findById(id)).thenReturn(Optional.of(entity));

            ProductiveUnitResponseDTO result = productiveUnitService.findById(id);

            assertThat(result.id()).isEqualTo(id);
            assertThat(result.latitude()).isEqualTo(-23.5505);
            assertThat(result.longitude()).isEqualTo(-46.6333);
            verify(productiveUnitRepository).findById(id);
        }

        @Test
        @DisplayName("should throw when productive unit does not exist")
        void shouldThrowWhenProductiveUnitDoesNotExist() {
            UUID id = UUID.randomUUID();
            when(productiveUnitRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productiveUnitService.findById(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Productive unit not found");

            verify(productiveUnitRepository).findById(id);
        }
    }

    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("should create productive unit with valid data")
        void shouldCreateProductiveUnitWithValidData() throws Exception {
            CreateProductiveUnitRequestDTO request = new CreateProductiveUnitRequestDTO(
                    "Fazenda Sao Joao",
                    "FSJ-001",
                    -23.5505,
                    -46.6333,
                    1500.5
            );
            ProductiveUnitEntity savedEntity = createTestEntity(UUID.randomUUID(), "FSJ-001");
            when(productiveUnitRepository.existsByCode("FSJ-001")).thenReturn(false);
            when(productiveUnitRepository.save(any(ProductiveUnitEntity.class))).thenReturn(savedEntity);

            ProductiveUnitResponseDTO result = productiveUnitService.create(request);

            assertThat(result.id()).isNotNull();
            assertThat(result.name()).isEqualTo("Fazenda Sao Joao");
            assertThat(result.code()).isEqualTo("FSJ-001");
            assertThat(result.areaHectares()).isEqualTo(1500.5);
            verify(productiveUnitRepository).existsByCode("FSJ-001");
            verify(productiveUnitRepository).save(any(ProductiveUnitEntity.class));
        }

        @Test
        @DisplayName("should reject duplicate code")
        void shouldRejectDuplicateCode() {
            CreateProductiveUnitRequestDTO request = new CreateProductiveUnitRequestDTO(
                    "Fazenda Sao Joao",
                    "FSJ-001",
                    -23.5505,
                    -46.6333,
                    1500.5
            );
            when(productiveUnitRepository.existsByCode("FSJ-001")).thenReturn(true);

            assertThatThrownBy(() -> productiveUnitService.create(request))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("code already exists");

            verify(productiveUnitRepository).existsByCode("FSJ-001");
            verify(productiveUnitRepository, never()).save(any(ProductiveUnitEntity.class));
        }
    }
}
