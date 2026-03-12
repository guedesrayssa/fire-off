package com.suzano.risk.fwi;

import com.suzano.risk.model.WeatherData;

/**
 * Orquestrador do cálculo definitivo do FWI
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class FWICalculator {

    public static double computeFWI(
            WeatherData weather,
            double prevFFMC,
            double prevDMC,
            double prevDC
    ) {

        double temperature = weather.getTemperature();
        double humidity = weather.getHumidity();
        double windSpeed = weather.getWindSpeed();
        double rain = weather.getRain();

        double ffmc = FFMC.compute(prevFFMC, temperature, humidity, windSpeed, rain);

        double dmc = DMC.compute(temperature, humidity, rain, prevDMC);

        double dc = DC.compute(temperature, rain, prevDC);

        double isi = ISI.compute(windSpeed, ffmc);

        double bui = BUI.compute(dmc, dc);

        return FWI.compute(isi, bui);
    }
}