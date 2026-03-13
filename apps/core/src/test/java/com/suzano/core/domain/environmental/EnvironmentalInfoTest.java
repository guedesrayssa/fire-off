package com.suzano.core.domain.environmental;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para o record EnvironmentalInfo.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class EnvironmentalInfoTest {

    @Test
    void constructorSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 12);
        EnvironmentalInfo info = new EnvironmentalInfo(
                date,
                28.0,   // averageTemperatureCelsius
                45.0,   // averageHumidityPercent
                15.0,   // averageWindSpeedKmh
                3,      // historicalFireCount
                0.75,   // forestManagementIndex
                10      // daysSinceLastRain
        );

        assertEquals(date, info.collectionDate());
        assertEquals(28.0, info.averageTemperatureCelsius(), 0.0001);
        assertEquals(45.0, info.averageHumidityPercent(), 0.0001);
        assertEquals(15.0, info.averageWindSpeedKmh(), 0.0001);
        assertEquals(3, info.historicalFireCount());
        assertEquals(0.75, info.forestManagementIndex(), 0.0001);
        assertEquals(10, info.daysSinceLastRain());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            LocalDate date = LocalDate.of(2026, 2, 12);
            EnvironmentalInfo info = new EnvironmentalInfo(
                    date, 28.0, 45.0, 15.0, 3, 0.75, 10
            );
            assertEquals(30.0, info.averageTemperatureCelsius(), 0.0001);
        });
    }

    @Test
    void gettersSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 15);
        EnvironmentalInfo info = new EnvironmentalInfo(
                date,
                32.5,   // averageTemperatureCelsius
                35.0,   // averageHumidityPercent
                25.0,   // averageWindSpeedKmh
                5,      // historicalFireCount
                0.60,   // forestManagementIndex
                20      // daysSinceLastRain
        );

        assertEquals(date, info.collectionDate());
        assertEquals(32.5, info.averageTemperatureCelsius(), 0.0001);
        assertEquals(35.0, info.averageHumidityPercent(), 0.0001);
        assertEquals(25.0, info.averageWindSpeedKmh(), 0.0001);
        assertEquals(5, info.historicalFireCount());
        assertEquals(0.60, info.forestManagementIndex(), 0.0001);
        assertEquals(20, info.daysSinceLastRain());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            LocalDate date = LocalDate.of(2026, 2, 15);
            EnvironmentalInfo info = new EnvironmentalInfo(
                    date, 32.5, 35.0, 25.0, 5, 0.60, 20
            );
            assertEquals(40.0, info.averageTemperatureCelsius(), 0.0001);
        });
    }

    @Test
    void immutabilitySuccess() {
        // Records sao imutaveis por design - nao ha setters
        LocalDate date = LocalDate.of(2026, 2, 12);
        EnvironmentalInfo info1 = new EnvironmentalInfo(
                date, 28.0, 45.0, 15.0, 3, 0.75, 10
        );

        // Para "alterar" um record, criamos uma nova instancia
        EnvironmentalInfo info2 = new EnvironmentalInfo(
                date,
                35.0,   // temperatura alterada
                info1.averageHumidityPercent(),
                info1.averageWindSpeedKmh(),
                info1.historicalFireCount(),
                info1.forestManagementIndex(),
                info1.daysSinceLastRain()
        );

        // info1 permanece inalterado
        assertEquals(28.0, info1.averageTemperatureCelsius(), 0.0001);
        // info2 tem o novo valor
        assertEquals(35.0, info2.averageTemperatureCelsius(), 0.0001);
    }

    @Test
    void equalsAndHashCodeSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 12);
        EnvironmentalInfo info1 = new EnvironmentalInfo(
                date, 28.0, 45.0, 15.0, 3, 0.75, 10
        );
        EnvironmentalInfo info2 = new EnvironmentalInfo(
                date, 28.0, 45.0, 15.0, 3, 0.75, 10
        );
        EnvironmentalInfo info3 = new EnvironmentalInfo(
                date, 30.0, 45.0, 15.0, 3, 0.75, 10 // temperatura diferente
        );

        assertEquals(info1, info2);
        assertEquals(info1.hashCode(), info2.hashCode());
        assertNotEquals(info1, info3);
    }

    @Test
    void toStringSuccess() {
        LocalDate date = LocalDate.of(2026, 2, 12);
        EnvironmentalInfo info = new EnvironmentalInfo(
                date, 28.0, 45.0, 15.0, 3, 0.75, 10
        );

        String str = info.toString();
        assertNotNull(str);
        assertTrue(str.contains("EnvironmentalInfo"));
        assertTrue(str.contains("28.0"));
        assertTrue(str.contains("45.0"));
    }

    @Test
    void differentDatesAreNotEqual() {
        EnvironmentalInfo info1 = new EnvironmentalInfo(
                LocalDate.of(2026, 2, 12), 28.0, 45.0, 15.0, 3, 0.75, 10
        );
        EnvironmentalInfo info2 = new EnvironmentalInfo(
                LocalDate.of(2026, 2, 13), 28.0, 45.0, 15.0, 3, 0.75, 10 // data diferente
        );

        assertNotEquals(info1, info2);
    }

    @Test
    void nullDateAllowed() {
        // Records permitem null em seus campos por padrao
        EnvironmentalInfo info = new EnvironmentalInfo(
                null, 28.0, 45.0, 15.0, 3, 0.75, 10
        );

        assertNull(info.collectionDate());
    }
}
