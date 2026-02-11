import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Foco {
    private int id;
    private float latitude;
    private float longitude;
    private String nivel;
    private String status;
    private LocalDateTime iniciado_em;
    private LocalDateTime finalizado_em;
    private String tipo_de_incendio;
    private UnidadeProdutiva unidadeProdutiva;
    private List<Recurso> recursosAtendimento;

    public Foco(int id, float latitude, float longitude, String nivel, String status, LocalDateTime iniciado_em, String tipo_de_incendio, UnidadeProdutiva unidadeProdutiva) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.finalizado_em = null;
        this.tipo_de_incendio = tipo_de_incendio;
        this.unidadeProdutiva = unidadeProdutiva;
        this.recursosAtendimento = new ArrayList<>();
    }

    public String atualizar_status() {
        return this.status;
    }

    public static void main(){
    }
}