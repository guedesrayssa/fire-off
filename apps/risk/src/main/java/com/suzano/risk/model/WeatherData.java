package com.suzano.risk.model;

/**
 * Guarda os dados meteorologicos necessarios para o calculo do FWI.
 *
 * @param temperature temperatura em graus Celsius
 * @param humidity humidade relativa em porcentagem
 * @param windSpeed velocidade do vento em km/h
 * @param rain precipitacao em mm
 * 
 * @author Grupo 04
 * @version 0.4
 * @since Sprint 4
 */
public record WeatherData(double temperature, double humidity, double windSpeed, double rain) {

}
