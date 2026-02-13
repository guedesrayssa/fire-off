package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Rastreador {
    private int id;
    private double latitude;
    private double longitude;
    private List<Recurso> recursos;

    public Rastreador(int id, double latitude, double longitude) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.recursos = new ArrayList<>();
    }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public List<Recurso> getRecursos() { return recursos; }

    public void setId(int id) { this.id = id; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setRecursos(List<Recurso> recursos) { this.recursos = recursos; }

}