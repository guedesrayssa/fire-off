package com.suzano.risk.fwi;

public class ISI {

    public static double compute(double windSpeed, double ffmc) {

        double mo = 147.2 * (101 - ffmc) / (59.5 + ffmc); // converte ffmc para umidade

        double ff = 19.115 * Math.exp(-0.1386 * mo)
                * (1 + Math.pow(mo, 5.31) / 49300000); // função de propagação do fogo

        double fw = Math.exp(0.05039 * windSpeed); // efeito do vento

        return ff * fw;
    }
}