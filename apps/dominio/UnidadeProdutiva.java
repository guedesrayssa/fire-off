import java.util.ArrayList;
import java.util.List;

public class UnidadeProdutiva {
    private int id;
    private String nome;
    private Fazenda fazenda;
    private List<InfosAmbientais> infosAmbientais;
    private List<Foco> focos;

    public UnidadeProdutiva(int id, String nome, Fazenda fazenda) {
        this.id = id;
        this.nome = nome;
        this.fazenda = fazenda;
        this.infosAmbientais = new ArrayList<>();
        this.focos = new ArrayList<>();
    }

    public static void main(){
    }
}