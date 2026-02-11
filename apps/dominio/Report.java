import java.time.LocalDateTime;

public class Report {
    private int id;
    private String tipo;
    private LocalDateTime timestamp;
    private Ocorrencia ocorrencia;

    public Report(int id, String tipo, LocalDateTime timestamp, Ocorrencia ocorrencia) {
        this.id = id;
        this.tipo = tipo;
        this.timestamp = timestamp;
        this.ocorrencia = ocorrencia;
    }

    public static void main(){
    }
}