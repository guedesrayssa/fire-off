import java.util.ArrayList;
import java.util.List;

public class Nucleo {
    private int id;
    private String nome;
    private UnidadeFlorestal unidade;
    private List<Fazenda> fazendas;

    public Nucleo(int id, String nome, UnidadeFlorestal unidade) {
        this.id = id;
        this.nome = nome;
        this.unidade = unidade;
        this.fazendas = new ArrayList<>();
    }

    public static void main(){
    }
}