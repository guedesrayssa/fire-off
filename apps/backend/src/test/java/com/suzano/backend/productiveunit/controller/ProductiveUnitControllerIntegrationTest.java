package com.suzano.backend.productiveunit.controller;

import com.suzano.backend.productiveunit.dto.ProductiveUnitResponseDTO;
import com.suzano.backend.productiveunit.service.ProductiveUnitService;
import com.suzano.backend.shared.exception.GlobalExceptionHandler;
import com.suzano.backend.shared.exception.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ProductiveUnitController.class,
        excludeAutoConfiguration = {
                SecurityAutoConfiguration.class,
                SecurityFilterAutoConfiguration.class
        },
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.REGEX,
                pattern = "com\\.suzano\\.backend\\.auth\\..*"
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
@DisplayName("ProductiveUnitController Tests")
class ProductiveUnitControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductiveUnitService productiveUnitService;

    private static final UUID TEST_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
    private static final Instant TEST_TIME = Instant.parse("2026-03-23T10:00:00Z");

    private ProductiveUnitResponseDTO createTestUnit() {
        return new ProductiveUnitResponseDTO(
                TEST_ID,
                "Unidade Produtiva Norte",
                "UP-001",
                -23.5505,
                -46.6333,
                1500.0,
                TEST_TIME
        );
    }

    @Nested
    @DisplayName("GET /api/productive-units")
    class FindAllTests {

        @Test
        @DisplayName("should return all productive units")
        void shouldReturnAllProductiveUnits() throws Exception {
            when(productiveUnitService.findAll()).thenReturn(List.of(createTestUnit()));

            mockMvc.perform(get("/api/productive-units"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id").value(TEST_ID.toString()))
                    .andExpect(jsonPath("$[0].name").value("Unidade Produtiva Norte"))
                    .andExpect(jsonPath("$[0].code").value("UP-001"))
                    .andExpect(jsonPath("$[0].latitude").value(-23.5505))
                    .andExpect(jsonPath("$[0].longitude").value(-46.6333))
                    .andExpect(jsonPath("$[0].areaHectares").value(1500.0))
                    .andExpect(jsonPath("$[0].createdAt", notNullValue()));

            verify(productiveUnitService).findAll();
        }

        @Test
        @DisplayName("should return empty list when no productive units exist")
        void shouldReturnEmptyListWhenNoProductiveUnitsExist() throws Exception {
            when(productiveUnitService.findAll()).thenReturn(List.of());

            mockMvc.perform(get("/api/productive-units"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));

            verify(productiveUnitService).findAll();
        }
    }

    @Nested
    @DisplayName("GET /api/productive-units/{id}")
    class FindByIdTests {

        @Test
        @DisplayName("should return productive unit by id")
        void shouldReturnProductiveUnitById() throws Exception {
            when(productiveUnitService.findById(TEST_ID)).thenReturn(createTestUnit());

            mockMvc.perform(get("/api/productive-units/{id}", TEST_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(TEST_ID.toString()))
                    .andExpect(jsonPath("$.name").value("Unidade Produtiva Norte"))
                    .andExpect(jsonPath("$.code").value("UP-001"))
                    .andExpect(jsonPath("$.latitude").value(-23.5505))
                    .andExpect(jsonPath("$.longitude").value(-46.6333))
                    .andExpect(jsonPath("$.areaHectares").value(1500.0))
                    .andExpect(jsonPath("$.createdAt", notNullValue()));

            verify(productiveUnitService).findById(TEST_ID);
        }

        @Test
        @DisplayName("should return 404 when productive unit does not exist")
        void shouldReturnNotFoundWhenProductiveUnitDoesNotExist() throws Exception {
            UUID missingId = UUID.randomUUID();
            when(productiveUnitService.findById(missingId))
                    .thenThrow(new NotFoundException("Productive unit not found with id: " + missingId));

            mockMvc.perform(get("/api/productive-units/{id}", missingId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"))
                    .andExpect(jsonPath("$.message").value("Productive unit not found with id: " + missingId));

            verify(productiveUnitService).findById(missingId);
        }
    }

    @Nested
    @DisplayName("POST /api/productive-units")
    class CreateTests {

        @Test
        @DisplayName("should create productive unit")
        void shouldCreateProductiveUnit() throws Exception {
            when(productiveUnitService.create(any())).thenReturn(createTestUnit());

            mockMvc.perform(post("/api/productive-units")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "name": "Unidade Produtiva Norte",
                                      "code": "UP-001",
                                      "latitude": -23.5505,
                                      "longitude": -46.6333,
                                      "areaHectares": 1500.0
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(TEST_ID.toString()))
                    .andExpect(jsonPath("$.name").value("Unidade Produtiva Norte"))
                    .andExpect(jsonPath("$.code").value("UP-001"))
                    .andExpect(jsonPath("$.latitude").value(-23.5505))
                    .andExpect(jsonPath("$.longitude").value(-46.6333))
                    .andExpect(jsonPath("$.areaHectares").value(1500.0))
                    .andExpect(jsonPath("$.createdAt").value(TEST_TIME.toString()));

            verify(productiveUnitService).create(any());
        }
    }
}
