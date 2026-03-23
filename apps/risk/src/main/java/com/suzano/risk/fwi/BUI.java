package com.suzano.risk.fwi;

/**
 * O Fire Weather Index (FWI) é um sistema desenvolvido pelo Canadian Forest
 * Service para estimar o potencial de propagação de incêndios florestais com
 * base em condições meteorológicas. O modelo utiliza variáveis como
 * temperatura do ar, umidade relativa, velocidade do vento e precipitação
 * para calcular uma série de índices intermediários que descrevem o estado
 * de umidade do combustível e o comportamento potencial do fogo. O índice 
 * calculado nesta classe é o BUI.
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



public class BUI {

    /**
     * Calcula o Buildup Index (BUI).
     * <p>
     * O BUI estima a quantidade total de combustivel disponivel para queima,
     * combinando DMC (camada intermediaria) e DC (camada profunda).
     * Varia de 0 a ~200, onde valores maiores indicam mais combustivel disponivel.
     * </p>
     * <p>
     * O calculo considera:
     * <ul>
     *   <li>Quando DMC e baixo relativo ao DC: combustivel superficial domina</li>
     *   <li>Quando DMC e alto relativo ao DC: combustivel medio domina</li>
     * </ul>
     * </p>
     *
     * @param dmc Duff Moisture Code calculado
     * @param dc  Drought Code calculado
     * @return BUI calculado (minimo 0), onde maior = mais combustivel disponivel
     */
    public static double compute(double dmc, double dc) {

        double bui;

        if (dmc + 0.4 * dc == 0) {
            return 0;
        }

        if (dmc <= 0.4 * dc) {

            bui = (0.8 * dmc * dc) / (dmc + 0.4 * dc); // quando o DMC é baixo em relação ao DC, o combustível superficial domina o sistema

        } else {

            bui = dmc - (1 - (0.8 * dc) / (dmc + 0.4 * dc)) // quando o DMC é alto em relação ao DC, o combustível médio domina o sistema
                    * (0.92 + Math.pow(0.0114 * dmc, 1.7));
        }

        return Math.max(bui, 0); // Quanto maior o número, maior a quantidade de combustível disponível
    }
}