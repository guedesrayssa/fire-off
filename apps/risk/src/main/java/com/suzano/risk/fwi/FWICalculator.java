package com.suzano.risk.fwi;

import com.suzano.risk.model.WeatherData;

/**
 * Orquestrador do calculo do Fire Weather Index (FWI).
 * <p>
 * Esta classe coordena o calculo completo do indice FWI, invocando
 * sequencialmente os calculos dos indices intermediarios:
 * <ol>
 *   <li>FFMC - Fine Fuel Moisture Code (umidade do combustivel fino)</li>
 *   <li>DMC - Duff Moisture Code (umidade da camada organica)</li>
 *   <li>DC - Drought Code (indice de seca profunda)</li>
 *   <li>ISI - Initial Spread Index (velocidade inicial de propagacao)</li>
 *   <li>BUI - Buildup Index (combustivel total disponivel)</li>
 *   <li>FWI - Fire Weather Index (indice final de intensidade)</li>
 * </ol>
 * </p>
 *
 * @see FFMC
 * @see DMC
 * @see DC
 * @see ISI
 * @see BUI
 * @see FWI
 *
 * @author Grupo 04
 * @version 0.4
 * @since Sprint 4
 */
public class FWICalculator {

    /**
     * Calcula o Fire Weather Index completo a partir de dados meteorologicos.
     * <p>
     * Executa a cadeia completa de calculos FWI utilizando os valores
     * do dia anterior para FFMC, DMC e DC como entrada.
     * </p>
     *
     * @param weather  dados meteorologicos atuais (temperatura, umidade, vento, chuva)
     * @param prevFFMC valor do FFMC do dia anterior (tipicamente 85.0 no inicio)
     * @param prevDMC  valor do DMC do dia anterior (tipicamente 6.0 no inicio)
     * @param prevDC   valor do DC do dia anterior (tipicamente 15.0 no inicio)
     * @return indice FWI calculado, onde valores maiores indicam maior risco
     */
    public static double computeFWI(
            WeatherData weather,
            double prevFFMC,
            double prevDMC,
            double prevDC
    ) {

        double temperature = weather.temperature();
        double humidity = weather.humidity();
        double windSpeed = weather.windSpeed();
        double rain = weather.rain();

        double ffmc = FFMC.compute(prevFFMC, temperature, humidity, windSpeed, rain);

        double dmc = DMC.compute(temperature, humidity, rain, prevDMC);

        double dc = DC.compute(temperature, rain, prevDC);

        double isi = ISI.compute(windSpeed, ffmc);

        double bui = BUI.compute(dmc, dc);

        return FWI.compute(isi, bui);
    }
}