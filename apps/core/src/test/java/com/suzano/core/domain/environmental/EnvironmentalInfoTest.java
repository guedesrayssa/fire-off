package com.suzano.core.domain.environmental;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.enums.Biome;
import com.suzano.core.enums.Topography;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe EnvironmentalInfo.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class EnvironmentalInfoTest {

    @Test
    void constructorSuccess() {
        EnvironmentalInfo info = new EnvironmentalInfo();

        assertNotNull(info.getCollectionDate());
        assertEquals(0.5, info.getForestManagementIndex(), 0.0001);
        assertEquals(0.5, info.getVegetationDensity(), 0.0001);
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            EnvironmentalInfo info = new EnvironmentalInfo();
            assertEquals(1.0, info.getForestManagementIndex(), 0.0001);
        });
    }

    @Test
    void gettersSuccess() {
        EnvironmentalInfo info = new EnvironmentalInfo();
        info.setBiome(Biome.MATA_ATLANTICA);
        info.setTopography(Topography.HILLY);
        info.setAverageTemperatureCelsius(28.0);

        assertEquals(Biome.MATA_ATLANTICA, info.getBiome());
        assertEquals(Topography.HILLY, info.getTopography());
        assertEquals(28.0, info.getAverageTemperatureCelsius(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            EnvironmentalInfo info = new EnvironmentalInfo();
            info.setBiome(Biome.MATA_ATLANTICA);
            assertEquals(Biome.CERRADO, info.getBiome());
        });
    }

    @Test
    void settersSuccess() {
        EnvironmentalInfo info = new EnvironmentalInfo();

        LocalDate data = LocalDate.of(2026, 2, 12);
        info.setCollectionDate(data);
        info.setBiome(Biome.CERRADO);
        info.setTopography(Topography.FLAT);
        info.setAverageTemperatureCelsius(32.0);
        info.setAverageHumidityPercent(45.0);
        info.setAverageWindSpeedKmh(20.0);
        info.setHistoricalFireCount(5);
        info.setAnnualRainfallMm(1200.0);
        info.setForestManagementIndex(0.8);
        info.setVegetationDensity(0.7);
        info.setDaysSinceLastRain(15);
        info.setNotes("Area de risco moderado");

        assertEquals(data, info.getCollectionDate());
        assertEquals(Biome.CERRADO, info.getBiome());
        assertEquals(Topography.FLAT, info.getTopography());
        assertEquals(32.0, info.getAverageTemperatureCelsius(), 0.0001);
        assertEquals(45.0, info.getAverageHumidityPercent(), 0.0001);
        assertEquals(20.0, info.getAverageWindSpeedKmh(), 0.0001);
        assertEquals(5, info.getHistoricalFireCount());
        assertEquals(1200.0, info.getAnnualRainfallMm(), 0.0001);
        assertEquals(0.8, info.getForestManagementIndex(), 0.0001);
        assertEquals(0.7, info.getVegetationDensity(), 0.0001);
        assertEquals(15, info.getDaysSinceLastRain());
        assertEquals("Area de risco moderado", info.getNotes());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            EnvironmentalInfo info = new EnvironmentalInfo();
            info.setTopography(Topography.STEEP);
            assertEquals(Topography.FLAT, info.getTopography());
        });
    }
}
