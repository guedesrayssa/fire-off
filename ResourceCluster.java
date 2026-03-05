import java.util.List;
import java.util.Map;
import java.util.HashMap;


public interface ResourceCluster {
    List<Resource> filtrar(GeoPoint local, TipoRecurso tipo); // quem sao os recursos
    public List<DynamicResourceCluster> cluster(List<Resource> resources); // Agrupa os recursos em um unico cluster
    default Map<TipoRecurso, Integer> resumoPorTipo (GeoPoint local) {return new HashMap<>();} // Quantidade de recurso em cada região
}
