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
 * @version 0.4
 * @since Sprint 4
 */

public class ISI {

    /**
     * Calcula o Initial Spread Index (ISI).
     * <p>
     * O ISI estima a velocidade inicial de propagacao do fogo, combinando
     * o efeito do vento com a secura do combustivel fino (FFMC).
     * Varia de 0 a ~50, onde valores maiores indicam propagacao mais rapida.
     * </p>
     * <p>
     * O calculo considera:
     * <ul>
     *   <li>Funcao de propagacao baseada na umidade do combustivel</li>
     *   <li>Fator multiplicador exponencial do vento</li>
     * </ul>
     * </p>
     *
     * @param windSpeed velocidade do vento em km/h
     * @param ffmc      Fine Fuel Moisture Code calculado
     * @return ISI calculado, onde maior = propagacao mais rapida
     */
    public static double compute(double windSpeed, double ffmc) {

        double mo = 147.2 * (101 - ffmc) / (59.5 + ffmc); // converte ffmc para umidade

        double ff = 19.115 * Math.exp(-0.1386 * mo)
                * (1 + Math.pow(mo, 5.31) / 49300000); // função de propagação do fogo

        double fw = Math.exp(0.05039 * windSpeed); // efeito do vento

        return ff * fw;
    }
}