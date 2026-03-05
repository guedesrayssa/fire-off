package com.suzano.core.domain.resource;

import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import java.util.ArrayList;
import java.util.List;

public class DynamicResourceCluster {
    private GeoPoint centroid;
    private final ResourceType type;
    private final List<Resource> resources;

    public DynamicResourceCluster(Resource firstResource) {
        this.type = firstResource.getType(); // Pega o tipo do recurso real
        this.resources = new ArrayList<>();
        // O centroide começa onde o primeiro recurso está
        this.centroid = firstResource.getLocation(); 
        addResource(firstResource);
    }

    public void addResource(Resource resource) {
        if (resource.getType() != this.type) {
            throw new IllegalArgumentException("Recurso incompatível com o cluster");
        }
        
        this.resources.add(resource);
        calculateCentroid(); 
    }

    public void calculateCentroid() {
        if (resources.isEmpty()) return;

        double sumLat = 0.0;
        double sumLon = 0.0;
        double sumAlt = 0.0;

        for (Resource r : resources) {


            sumLat += r.getLocation().lat();
            sumLon += r.getLocation().lon();
            sumAlt += r.getLocation().altitude(); 
        }

        int total = resources.size();

        this.centroid = new GeoPoint(sumLat / total, sumLon / total, sumAlt / total);
    }


    public double distanceToCentroid(Resource otherResource) {
        return this.centroid.preciseDistanceTo(otherResource.getLocation());
    }

    public



    // Getters
    public GeoPoint getCentroid() { return this.centroid; }
    public ResourceType getType() { return this.type; }
    public List<Resource> getResources() { return this.resources; }
}