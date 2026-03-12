package com.suzano.risk.fwi;

/**
 * O Fire Weather Index (FWI) é um sistema desenvolvido pelo Canadian Forest
 * Service para estimar o potencial de propagação de incêndios florestais com
 * base em condições meteorológicas. O modelo utiliza variáveis como
 * temperatura do ar, umidade relativa, velocidade do vento e precipitação
 * para calcular uma série de índices intermediários que descrevem o estado
 * de umidade do combustível e o comportamento potencial do fogo. O índice 
 * calculado nesta classe é o ISI.
 * 
 * O sistema FWI foi formalmente descrito por Van Wagner e amplamente adotado
 * em sistemas de monitoramento de incêndios florestais ao redor do mundo.
 *
 * Referência:
 * Van Wagner, C. E. (1987). Development and Structure of the Canadian Forest
 * Fire Weather Index System. Canadian Forestry Service, Forestry Technical
 * Report 35.
 * 
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class ISI { // velocidade inicial de propagação do fogo, varia de 0 a 50 km/h aprox

    public static double compute(double windSpeed, double ffmc) {

        double mo = 147.2 * (101 - ffmc) / (59.5 + ffmc); // converte ffmc para umidade

        double ff = 19.115 * Math.exp(-0.1386 * mo)
                * (1 + Math.pow(mo, 5.31) / 49300000); // função de propagação do fogo

        double fw = Math.exp(0.05039 * windSpeed); // efeito do vento

        return ff * fw;
    }
}