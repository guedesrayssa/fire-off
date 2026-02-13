package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Rastreador {
    private int id;
    private double latitude;
    private double longitude;
    private int id_local;
    private List<Integer> id_recursos_disponiveis;

    public Rastreador(int id, double latitude, double longitude, int id_local) {
        requirePositive("id", id);
        requirePositive("id_local", id_local);
        requireLatitude(latitude);
        requireLongitude(longitude);
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.id_local = id_local;
        this.id_recursos_disponiveis = new ArrayList<>();
    }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public int getIdLocal() { return id_local; }
    public List<Integer> getIdRecursosDisponiveis() { return id_recursos_disponiveis; }

    private static void requirePositive(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " deve ser maior que zero");
        }
    }

    private static void requireLatitude(double value) {
        if (value < -90.0 || value > 90.0) {
            throw new IllegalArgumentException("latitude fora do intervalo");
        }
    }

    private static void requireLongitude(double value) {
        if (value < -180.0 || value > 180.0) {
            throw new IllegalArgumentException("longitude fora do intervalo");
        }
    }
}