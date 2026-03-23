package com.suzano.risk.fwi;

/**
 * O Fire Weather Index (FWI) é um sistema desenvolvido pelo Canadian Forest
 * Service para estimar o potencial de propagação de incêndios florestais com
 * base em condições meteorológicas. O modelo utiliza variáveis como
 * temperatura do ar, umidade relativa, velocidade do vento e precipitação
 * para calcular uma série de índices intermediários que descrevem o estado
 * de umidade do combustível e o comportamento potencial do fogo. O índice 
 * calculado nesta classe é o DC.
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

public class DC {

    /**
     * Calcula o Drought Code (DC).
     * <p>
     * O DC mede o deficit de umidade nas camadas profundas do solo florestal.
     * Varia de 0 a ~800, onde valores maiores indicam seca mais severa e
     * maior disponibilidade de combustivel profundo.
     * </p>
     * <p>
     * O calculo considera:
     * <ul>
     *   <li>Efeito da chuva efetiva (acima de 2.8mm)</li>
     *   <li>Taxa de secagem baseada na temperatura</li>
     * </ul>
     * </p>
     *
     * @param temperature temperatura do ar em graus Celsius
     * @param rain        precipitacao nas ultimas 24h em mm
     * @param prevDC      DC do dia anterior (valor inicial tipico: 15.0)
     * @return DC calculado (0-800), onde maior = solo mais seco
     */
    public static double compute(double temperature, double rain, double prevDC) {

        double dc = prevDC;

        // efeito da chuva
        if (rain > 2.8) {

            double rd = 0.83 * rain - 1.27; // chuva efetiva

            double Qo = 800 * Math.exp(-prevDC / 400.0); // umidade equivalente

            double Qr = Qo + 3.937 * rd; // efeito da chuva

            dc = 400 * Math.log(800 / Qr); // converte de volta para o índice DC
        }

        // efeito da secagem
        double V = 0.36 * (temperature + 2.8);

        dc += V;

        return dc; // Quanto maior o valor, mais seco
    }
}