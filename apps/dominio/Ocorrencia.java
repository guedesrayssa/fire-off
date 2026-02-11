import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ocorrencia {
    private int id;
    private String nome;
    private String status;
    private LocalDateTime iniciado_em;
    private LocalDateTime encerrado_em;
    private int count_reports;
    private float latitude;
    private float longitude;
    private String nivel;
    private int id_fazenda;
    private List<Foco> focos;
    private List<Report> reports;

    public Ocorrencia(int id, String nome, String status, LocalDateTime iniciado_em, int count_reports, float latitude, float longitude, String nivel, int id_fazenda) {
        this.id = id;
        this.nome = nome;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.count_reports = count_reports;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.id_fazenda = id_fazenda;
        this.focos = new ArrayList<>();
        this.reports = new ArrayList<>();
    }

    public int calcularDistancia() {
        return 0;
    }

    public static void main(){
    }
}