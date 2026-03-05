import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ResourceClusterManager implements ResourceCluster {
    private final List<Resource> allResources;
    private static final double GROUPING_RADIUS_KM = 5.0; 

    public ResourceClusterManager() {
        this.allResources = new ArrayList<>();
    }

    public void registerResource(Resource res) {
        allResources.add(res);
    }

    @Override
    public List<Resource> filtrar(GeoPoint local, ResourceType type) {
        List<Resource> filtered = new ArrayList<>();

        for (Resource res : allResources) {
    
            if (res.getType() == type && res.getLocation().isWithin(local, 10.0)) {
                filtered.add(res);
            }
        }
        return filtered;
    }

    @Override
    public List<DynamicResourceCluster> cluster(List<Resource> resources) {
        List<DynamicResourceCluster> clusters = new ArrayList<>();

        for (Resource res : resources) {
            boolean grouped = false;

            for (DynamicResourceCluster existingCluster : clusters) {
                // Chamada direta do método que você criou na classe do cluster
                if (existingCluster.getType() == res.getType() && 
                    existingCluster.distanceToCentroid(res) <= GROUPING_RADIUS_KM) {
                    
                    existingCluster.addResource(res);
                    grouped = true;
                    break;
                }
            }
            
            if (!grouped) {
                clusters.add(new DynamicResourceCluster(res));
            }
        }
        return clusters;
    }

    @Override
    public Map<ResourceType, Integer> resumoPorTipo(GeoPoint local) {
        return allResources.stream()
            .filter(r -> r.getLocation().isWithin(local, 15.0)) 
            .collect(Collectors.groupingBy(
                Resource::getType, 
                Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
            ));
    }
}