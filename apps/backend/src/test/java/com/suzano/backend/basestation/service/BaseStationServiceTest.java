package com.suzano.backend.baseStation.service;

import com.suzano.backend.baseStation.dto.BaseStationResponseDTO;
import com.suzano.backend.baseStation.entity.BaseStationEntity;
import com.suzano.backend.baseStation.repository.BaseStationRepository;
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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BaseStationService")
class BaseStationServiceTest {

    @Mock
    private BaseStationRepository baseStationRepository;

    @InjectMocks
    private BaseStationService baseStationService;

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    private BaseStationEntity createTestBaseStation(UUID id, String name) throws Exception {
        Point location = GEOMETRY_FACTORY.createPoint(new Coordinate(-46.6333, -23.5505));
        Instant now = Instant.now();

        BaseStationEntity baseStation = new BaseStationEntity(
                id,
                name,
                location,
                now
        );

        return baseStation;
    }

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {

        @Test
        @DisplayName("should return all base stations")
        void shouldReturnAllBaseStations() throws Exception {
            BaseStationEntity station1 = createTestBaseStation(UUID.randomUUID(), "Base Norte");
            BaseStationEntity station2 = createTestBaseStation(UUID.randomUUID(), "Base Sul");
            when(baseStationRepository.findAll()).thenReturn(List.of(station1, station2));

            List<BaseStationResponseDTO> result = baseStationService.findAll();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).name()).isEqualTo("Base Norte");
            assertThat(result.get(1).name()).isEqualTo("Base Sul");
            verify(baseStationRepository).findAll();
        }

        @Test
        @DisplayName("should return empty list when no base stations exist")
        void shouldReturnEmptyListWhenNoBaseStationsExist() {
            when(baseStationRepository.findAll()).thenReturn(List.of());

            List<BaseStationResponseDTO> result = baseStationService.findAll();

            assertThat(result).isEmpty();
            verify(baseStationRepository).findAll();
        }
    }

    @Nested
    @DisplayName("findById(UUID)")
    class FindByIdTests {

        @Test
        @DisplayName("should return base station when found")
        void shouldReturnBaseStationWhenFound() throws Exception {
            UUID id = UUID.randomUUID();
            BaseStationEntity station = createTestBaseStation(id, "Base Teste");
            when(baseStationRepository.findById(id)).thenReturn(Optional.of(station));

            BaseStationResponseDTO result = baseStationService.findById(id);

            assertThat(result.id()).isEqualTo(id);
            assertThat(result.name()).isEqualTo("Base Teste");
            assertThat(result.latitude()).isEqualTo(-23.5505);
            assertThat(result.longitude()).isEqualTo(-46.6333);
            assertThat(result.createdAt()).isNotNull();
            verify(baseStationRepository).findById(id);
        }

        @Test
        @DisplayName("should throw NotFoundException when base station not found")
        void shouldThrowNotFoundExceptionWhenBaseStationNotFound() {
            UUID id = UUID.randomUUID();
            when(baseStationRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> baseStationService.findById(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("Base de operacao")
                    .hasMessageContaining(id.toString());
            verify(baseStationRepository).findById(id);
        }
    }
}
