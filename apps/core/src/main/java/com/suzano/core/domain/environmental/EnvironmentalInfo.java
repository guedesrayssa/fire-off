package com.suzano.core.domain.environmental;

import com.suzano.core.enums.Biome;
import com.suzano.core.enums.Topography;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Informações Ambientais.
 * Contém dados ambientais de uma unidade produtiva para análise de risco de incêndio.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class EnvironmentalInfo {

    private LocalDate collectionDate;
    private Biome biome;
    private Topography topography;
    private double averageTemperatureCelsius;
    private double averageHumidityPercent;
    private double averageWindSpeedKmh;
    private int historicalFireCount;
    private double annualRainfallMm;
    private double forestManagementIndex;
    private double vegetationDensity;
    private int daysSinceLastRain;
    private String notes;

    /**
     * Cria uma instância de informações ambientais com valores padrão.
     */
    public EnvironmentalInfo() {
        this.collectionDate = LocalDate.now();
        this.forestManagementIndex = 0.5;
        this.vegetationDensity = 0.5;
    }

    // Getters e Setters

    /**
     * Retorna a data de coleta das informações.
     *
     * @return data de coleta
     */
    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    /**
     * Define a data de coleta das informações.
     *
     * @param collectionDate data de coleta
     */
    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    /**
     * Retorna o bioma da região.
     *
     * @return tipo de bioma
     */
    public Biome getBiome() {
        return biome;
    }

    /**
     * Define o bioma da região.
     *
     * @param biome tipo de bioma
     */
    public void setBiome(Biome biome) {
        this.biome = biome;
    }

    /**
     * Retorna a topografia do terreno.
     *
     * @return tipo de topografia
     */
    public Topography getTopography() {
        return topography;
    }

    /**
     * Define a topografia do terreno.
     *
     * @param topography tipo de topografia
     */
    public void setTopography(Topography topography) {
        this.topography = topography;
    }

    /**
     * Retorna a temperatura média em Celsius.
     *
     * @return temperatura em °C
     */
    public double getAverageTemperatureCelsius() {
        return averageTemperatureCelsius;
    }

    /**
     * Define a temperatura média em Celsius.
     *
     * @param averageTemperatureCelsius temperatura em °C
     */
    public void setAverageTemperatureCelsius(double averageTemperatureCelsius) {
        this.averageTemperatureCelsius = averageTemperatureCelsius;
    }

    /**
     * Retorna a umidade média em porcentagem.
     *
     * @return umidade entre 0 e 100%
     */
    public double getAverageHumidityPercent() {
        return averageHumidityPercent;
    }

    /**
     * Define a umidade média em porcentagem.
     *
     * @param averageHumidityPercent umidade entre 0 e 100%
     * @throws IllegalArgumentException se o valor estiver fora do intervalo
     */
    public void setAverageHumidityPercent(double averageHumidityPercent) {
        if (averageHumidityPercent < 0 || averageHumidityPercent > 100) {
            throw new IllegalArgumentException("Umidade deve estar entre 0 e 100%");
        }
        this.averageHumidityPercent = averageHumidityPercent;
    }

    /**
     * Retorna a velocidade média do vento em km/h.
     *
     * @return velocidade do vento
     */
    public double getAverageWindSpeedKmh() {
        return averageWindSpeedKmh;
    }

    /**
     * Define a velocidade média do vento em km/h.
     *
     * @param averageWindSpeedKmh velocidade do vento (não negativa)
     * @throws IllegalArgumentException se o valor for negativo
     */
    public void setAverageWindSpeedKmh(double averageWindSpeedKmh) {
        if (averageWindSpeedKmh < 0) {
            throw new IllegalArgumentException("Velocidade do vento não pode ser negativa");
        }
        this.averageWindSpeedKmh = averageWindSpeedKmh;
    }

    /**
     * Retorna a contagem histórica de incêndios na região.
     *
     * @return número de incêndios registrados
     */
    public int getHistoricalFireCount() {
        return historicalFireCount;
    }

    /**
     * Define a contagem histórica de incêndios.
     *
     * @param historicalFireCount número de incêndios (não negativo)
     * @throws IllegalArgumentException se o valor for negativo
     */
    public void setHistoricalFireCount(int historicalFireCount) {
        if (historicalFireCount < 0) {
            throw new IllegalArgumentException("Contagem de incêndios não pode ser negativa");
        }
        this.historicalFireCount = historicalFireCount;
    }

    /**
     * Retorna a precipitação anual em mm.
     *
     * @return precipitação anual
     */
    public double getAnnualRainfallMm() {
        return annualRainfallMm;
    }

    /**
     * Define a precipitação anual em mm.
     *
     * @param annualRainfallMm precipitação (não negativa)
     * @throws IllegalArgumentException se o valor for negativo
     */
    public void setAnnualRainfallMm(double annualRainfallMm) {
        if (annualRainfallMm < 0) {
            throw new IllegalArgumentException("Precipitação não pode ser negativa");
        }
        this.annualRainfallMm = annualRainfallMm;
    }

    /**
     * Retorna o índice de manejo florestal (IMA).
     *
     * @return índice entre 0.0 (ruim) e 1.0 (excelente)
     */
    public double getForestManagementIndex() {
        return forestManagementIndex;
    }

    /**
     * Define o índice florestal IMA.
     *
     * @param forestManagementIndex valor entre 0.0 (ruim) e 1.0 (excelente)
     * @throws IllegalArgumentException se o valor estiver fora do intervalo
     */
    public void setForestManagementIndex(double forestManagementIndex) {
        if (forestManagementIndex < 0 || forestManagementIndex > 1) {
            throw new IllegalArgumentException("Índice de manejo deve estar entre 0 e 1");
        }
        this.forestManagementIndex = forestManagementIndex;
    }

    /**
     * Retorna a densidade da vegetação.
     *
     * @return densidade entre 0.0 (esparsa) e 1.0 (densa)
     */
    public double getVegetationDensity() {
        return vegetationDensity;
    }

    /**
     * Define a densidade da vegetação.
     *
     * @param vegetationDensity valor entre 0.0 (esparsa) e 1.0 (densa)
     * @throws IllegalArgumentException se o valor estiver fora do intervalo
     */
    public void setVegetationDensity(double vegetationDensity) {
        if (vegetationDensity < 0 || vegetationDensity > 1) {
            throw new IllegalArgumentException("Densidade de vegetação deve estar entre 0 e 1");
        }
        this.vegetationDensity = vegetationDensity;
    }

    /**
     * Retorna os dias desde a última chuva.
     *
     * @return número de dias
     */
    public int getDaysSinceLastRain() {
        return daysSinceLastRain;
    }

    /**
     * Define os dias desde a última chuva.
     *
     * @param daysSinceLastRain número de dias (não negativo)
     * @throws IllegalArgumentException se o valor for negativo
     */
    public void setDaysSinceLastRain(int daysSinceLastRain) {
        if (daysSinceLastRain < 0) {
            throw new IllegalArgumentException("Dias desde última chuva não pode ser negativo");
        }
        this.daysSinceLastRain = daysSinceLastRain;
    }

    /**
     * Retorna as notas/observações adicionais.
     *
     * @return notas ou null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Define as notas/observações adicionais.
     *
     * @param notes notas
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Métodos de cálculo de risco

    /**
     * Calcula o índice de risco de incêndio baseado em fatores ambientais.
     * O cálculo considera temperatura, umidade, vento, histórico, dias sem chuva,
     * manejo florestal e topografia.
     *
     * @return 0 (Ainda vamos implementar este cálculo
     */
    public double calculateFireRiskIndex() {
        // Ainda vamos implementar este cálculo

        return 0;
    }

    /**
     * Verifica se o risco de incêndio está em nível crítico (>= 0.7).
     *
     * @return true se o risco for crítico
     */
    public boolean isCriticalRisk() {
        return calculateFireRiskIndex() >= 0.7;
    }

    /**
     * Verifica se o risco de incêndio está em nível alto (>= 0.5).
     *
     * @return true se o risco for alto ou superior
     */
    public boolean isHighRisk() {
        return calculateFireRiskIndex() >= 0.5;
    }

    /**
     * Retorna uma descrição textual do nível de risco.
     *
     * @return descrição do risco ("Muito Baixo" a "Extremo")
     */
    public String getRiskDescription() {
        double risk = calculateFireRiskIndex();
        if (risk >= 0.8) return "Extremo";
        if (risk >= 0.6) return "Alto";
        if (risk >= 0.4) return "Moderado";
        if (risk >= 0.2) return "Baixo";
        return "Muito Baixo";
    }

    @Override
    public String toString() {
        return String.format("EnvironmentalInfo[bioma=%s, risco=%.2f (%s)]",
                biome != null ? biome.getDisplayName() : "N/A",
                calculateFireRiskIndex(),
                getRiskDescription());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EnvironmentalInfo that)) return false;
        return Objects.equals(collectionDate, that.collectionDate)
                && biome == that.biome
                && topography == that.topography;
    }

    @Override
    public int hashCode() {
        return Objects.hash(collectionDate, biome, topography);
    }
}
