import java.util.ArrayList;
import java.util.List;

public class Rastreador {
    private int id;
    private float latitude;
    private float longitude;
    private List<Recurso> recursos_disponiveis;
    private int id_local;

    public Rastreador(int id, float latitude, float longitude, int id_local) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recursos_disponiveis = new ArrayList<>();
        this.id_local = id_local;
    }

    public List atualizar_disponibilidade() {
        return this.recursos_disponiveis;
    }

    public static void main(){
    }
}