import java.util.List;

public class Recurso {
    private int id_recurso;
    private int brigadistas;
    private String area_cobertura;
    private int tempo_preparacao;
    private float latitude;
    private float longitude;

    public Recurso(int id_recurso, int brigadistas, String area_cobertura, int tempo_preparacao, float latitude, float longitude) {
        this.id_recurso = id_recurso;
        this.brigadistas = brigadistas;
        this.area_cobertura = area_cobertura;
        this.tempo_preparacao = tempo_preparacao;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public List atualizar_brigadista() {
        return null;
    }
    public List atualizar_localizacao() {
        return null;
    }

    public static void main(){
    }
}