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
 * @version 0.3
 * @since Sprint 3
 */

public class DC {

    public static double compute(double temperature, double rain, double prevDC) { // o dc mede a seca profunda no solo e varia de 0 a 800 aprox.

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