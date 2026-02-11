import java.util.ArrayList;
import java.util.List;

public class UnidadeFlorestal {
    private int id;
    private String estado;
    private String nome;
    private List<Nucleo> nucleos;

    public UnidadeFlorestal(int id, String estado, String nome) {
        this.id = id;
        this.estado = estado;
        this.nome = nome;
        this.nucleos = new ArrayList<>();
    }

    public static void main(){
    }
}