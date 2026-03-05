package com.suzano.risk.fwi;

public class FFMC { // o ffmc (Fine Fuel Moisture Code) mede o quão seco esta o material fino na superficie e varia de 0 a 101 aprox.
    
    public double compute(double ffmcPrev, double temperature, double humidity, double windSpeed, double rain) {

        // mo é o conteúdo de umidade do combustivel e ffmcPrev é o ffmc do dia anterior
        double mo = 147.2 * (101 - ffmcPrev) / (59.5 + ffmcPrev); 

        if (rain > 0.5) { // no modelo FWI chuva menor que 0.5 mm não afeta o combustível
            
            double rf = rain - 0.5; // qtd efetiva de chuva

            // aqui o e**(-100/251 - mo) combustível mais seco (mo menor) permite maior aumento de umidade
            // 1 - e**(-6.93/rf) é a saturação da chuva
            double delta = 42.5 * Math.exp(-100 / (251.0 - mo)) * (1 - Math.exp(-6.93 / rf)) * rf; // calcula quanto a umidade do combustivel aumenta

            if (mo > 150) { // se o combustivel estava extremamente seco, a chuva penetra mais
                delta += 0.0015 * Math.pow(mo - 150, 2) * Math.sqrt(rf);
            }

            mo = Math.min(mo + delta, 250); // atualização da umidade
        }

        // umidade de equilibrio do combustivel quando está secando
        double Ed = 0.942 * Math.pow(humidity, 0.679)
                + 11 * Math.exp((humidity - 100) / 10) 
                + 0.18 * (21.1 - temperature) * (1 - Math.exp(-0.115 * humidity));

        // umidade de equililbrio quando combustivel está absorvendo umidade
        double Ew = 0.618 * Math.pow(humidity, 0.753)
                + 10 * Math.exp((humidity - 100) / 10)
                + 0.18 * (21.1 - temperature) * (1 - Math.exp(-0.115 * humidity));

        double m;

        if (mo > Ed) { // secagem

            // taxa de secagem
            double kd = (0.424 * (1 - Math.pow((100 - humidity) / 100, 1.7))
                    + 0.0694 * Math.sqrt(windSpeed) * (1 - Math.pow((100 - humidity) / 100, 8)))
                    * 0.581 * Math.exp(0.0365 * temperature);

            m = Ed + (mo - Ed) / Math.pow(10, kd); // move o combustível em direção ao equilibrio de secagem

        } else if (mo < Ew) { // molhamento

            // taxa de molhamento
            double kw = (0.424 * (1 - Math.pow(humidity / 100, 1.7))
                    + 0.0694 * Math.sqrt(windSpeed) * (1 - Math.pow(humidity / 100, 8)))
                    * 0.581 * Math.exp(0.0365 * temperature);

            m = Ew - (Ew - mo) / Math.pow(10, kw); // move o combustivel em direção ao equilibrio de molhamento

        } else { // equilibrio
            m = mo;
        }

        // ffmc alto --> combustivel seco --> fogo espalha rapido
        // ffmc baixo --> combustivel umido --> fogo espalha mais devagar
        return Math.min(59.5 * (250 - m) / (147.2 + m), 101); // converte de volta para ffmc


    }

}
