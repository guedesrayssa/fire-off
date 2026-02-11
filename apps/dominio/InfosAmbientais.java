import java.time.LocalDateTime;

public class InfosAmbientais {
    private int id;
    private LocalDateTime data_coleta;
    private String bioma;
    private String topografia;
    private String historico_temperatura;
    private String historico_incendios;
    private String historico_chuvas;
    private float ima;
    private UnidadeProdutiva unidadeProdutiva;

    public InfosAmbientais(int id, LocalDateTime data_coleta, String bioma, String topografia, String historico_temperatura, String historico_incendios, String historico_chuvas, float ima, UnidadeProdutiva unidadeProdutiva) {
        this.id = id;
        this.data_coleta = data_coleta;
        this.bioma = bioma;
        this.topografia = topografia;
        this.historico_temperatura = historico_temperatura;
        this.historico_incendios = historico_incendios;
        this.historico_chuvas = historico_chuvas;
        this.ima = ima;
        this.unidadeProdutiva = unidadeProdutiva;
    }

    public static void main(){
    }
}