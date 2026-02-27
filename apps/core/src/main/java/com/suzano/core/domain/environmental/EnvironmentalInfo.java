package com.suzano.core.domain.environmental;

import java.time.LocalDate;

/**
 * Informações Ambientais.
 * Contém dados ambientais de uma unidade produtiva para análise de risco de incêndio.
 * <p>
 * Esses dados são recorrentemente atualizados para refletir as condições atuais do ambiente,
 * como temperatura, umidade, vento, histórico de incêndios, entre outros fatores relevantes.
 * <p>
 * Não faz sentido guardar-los em um banco de dados ou vincular a outro dominio,
 * pois são informações que mudam constantemente e são usadas apenas para análise de risco em tempo real.
 * <p>
 * As variáveis foram interpretadas a partir <a href="https://ostr-backend-prod.azure.cloud.nrcan-rncan.gc.ca/server/api/core/bitstreams/5a865686-e097-40df-abc0-65f54c6ff379/content">deste artigo</a>
 *
 * @param collectionDate            data de coleta das informações ambientais
 * @param averageTemperatureCelsius temperatura média em graus Celsius
 * @param averageHumidityPercent    umidade relativa média em porcentagem
 * @param averageWindSpeedKmh       velocidade média do vento em km/h
 * @param historicalFireCount       número de incêndios históricos na região
 * @param forestManagementIndex     índice de manejo florestal (0.0 a 1.0)
 * @param daysSinceLastRain         dias desde a última chuva
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public record EnvironmentalInfo(
        LocalDate collectionDate,
        double averageTemperatureCelsius,
        double averageHumidityPercent,
        double averageWindSpeedKmh,
        int historicalFireCount,
        double forestManagementIndex,
        int daysSinceLastRain
) {

}
