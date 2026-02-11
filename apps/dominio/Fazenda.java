import java.util.ArrayList;
import java.util.List;

public class Fazenda {
    private int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private Nucleo nucleo;
    private List<UnidadeProdutiva> unidadesProdutivas;

    public Fazenda(int id, String nome, String cnpj, String endereco, Nucleo nucleo) {
        this.id = id;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.nucleo = nucleo;
        this.unidadesProdutivas = new ArrayList<>();
    }

    public static void main(){
    }
}