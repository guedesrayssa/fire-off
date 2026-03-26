package com.suzano.risk.fwi;

/**
 * O Fire Weather Index (FWI) é um sistema desenvolvido pelo Canadian Forest
 * Service para estimar o potencial de propagação de incêndios florestais com
 * base em condições meteorológicas. O modelo utiliza variáveis como
 * temperatura do ar, umidade relativa, velocidade do vento e precipitação
 * para calcular uma série de índices intermediários que descrevem o estado
 * de umidade do combustível e o comportamento potencial do fogo. O índice 
 * calculado nesta classe é o DMC.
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

public class DMC {

    /**
     * Calcula o Duff Moisture Code (DMC).
     * <p>
     * O DMC mede a umidade da camada organica intermediaria do solo florestal
     * (folhas em decomposicao, galhos). Varia de 0 a ~200, onde valores maiores
     * indicam material mais seco.
     * </p>
     * <p>
     * O calculo considera:
     * <ul>
     *   <li>Taxa de secagem baseada em temperatura e umidade</li>
     *   <li>Efeito da chuva (efetiva acima de 1.5mm)</li>
     * </ul>
     * </p>
     *
     * @param temperature temperatura do ar em graus Celsius
     * @param humidity    umidade relativa em porcentagem (0-100)
     * @param rain        precipitacao nas ultimas 24h em mm
     * @param prevDMC     DMC do dia anterior (valor inicial tipico: 6.0)
     * @return DMC calculado (0-200), onde maior = material mais seco
     */
    public static double compute(double temperature, double humidity, double rain, double prevDMC) {
        double rk = 1.894 * (temperature + 1.1) * (100 - humidity) * 0.0001; // taxa de secagem do material orgânico, depende da temperatura e umidade

        double pr = prevDMC; 

        if (rain > 1.5) {
            double re = rain- 1.5;
            pr = prevDMC - (1000 * re) / (48.77 + prevDMC); // efeito da chuva na umidade do combustível
        }

        return pr + rk; // DMC depois da chuva + taxa de secagem
    }
}
