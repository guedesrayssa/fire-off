package com.suzano.risk.fwi;

/**
 * O Fire Weather Index (FWI) é um sistema desenvolvido pelo Canadian Forest
 * Service para estimar o potencial de propagação de incêndios florestais com
 * base em condições meteorológicas. O modelo utiliza variáveis como
 * temperatura do ar, umidade relativa, velocidade do vento e precipitação
 * para calcular uma série de índices intermediários que descrevem o estado
 * de umidade do combustível e o comportamento potencial do fogo. O índice 
 * calculado nesta classe é o FWI.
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

public class FWI {

    public static double compute(double isi, double bui) { // Mede a intensidade potencial de um incêndio e varia de 0 a 100 aprox.

        double bb; // variavel intermediaria que representa a energia potencial do fogo antes da escala final do índice.

        if (bui <= 80) { // influencia do combustível (quantidade média)

            bb = 0.1 * isi * (0.626 * Math.pow(bui, 0.809) + 2);

        } else { // grande quantidade de combustível seco

            bb = 0.1 * isi * (1000 / (25 + 108.64 * Math.exp(-0.023 * bui)));
        }

        if (bb <= 1) {
            return bb; // se a energia potencial do fogo for muito pequena
        }

        // transformação empírica para ajustar a distribuição estatística do índice e melhorar a correlação com intensidade real de incêndios (não linear)
        return Math.exp(2.72 * Math.pow(Math.log(bb), 0.647)); 
    }
}