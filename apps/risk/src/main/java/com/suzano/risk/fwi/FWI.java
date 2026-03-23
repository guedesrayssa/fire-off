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
 * @version 0.4
 * @since Sprint 4
 */

public class FWI {

    /**
     * Calcula o Fire Weather Index (FWI) final.
     * <p>
     * O FWI mede a intensidade potencial de um incendio florestal, combinando
     * a velocidade de propagacao (ISI) com o combustivel disponivel (BUI).
     * Varia de 0 a ~100, onde valores maiores indicam maior risco.
     * </p>
     * <p>
     * Classificacao tipica:
     * <ul>
     *   <li>0-5: Muito baixo</li>
     *   <li>5-10: Baixo</li>
     *   <li>10-20: Moderado</li>
     *   <li>20-30: Alto</li>
     *   <li>30+: Muito alto/Extremo</li>
     * </ul>
     * </p>
     *
     * @param isi Initial Spread Index calculado
     * @param bui Buildup Index calculado
     * @return FWI calculado, onde maior = maior intensidade potencial
     */
    public static double compute(double isi, double bui) {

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