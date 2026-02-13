package com.suzano.dominio;

import java.util.List;

public class Recurso {
    private int id_recurso;
    private int brigadistas;
    private String area_cobertura;
    private int tempo_preparacao;
    private double latitude;
    private double longitude;

    public Recurso(int id_recurso, int brigadistas, String area_cobertura, int tempo_preparacao, double latitude, double longitude) {
        requirePositive("id_recurso", id_recurso);
        requireNonNegative("brigadistas", brigadistas);
        requireNonBlank("area_cobertura", area_cobertura);
        requireNonNegative("tempo_preparacao", tempo_preparacao);
        requireLatitude(latitude);
        requireLongitude(longitude);
        this.id_recurso = id_recurso;
        this.brigadistas = brigadistas;
        this.area_cobertura = area_cobertura;
        this.tempo_preparacao = tempo_preparacao;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int getIdRecurso() { return id_recurso; }
    public int getBrigadistas() { return brigadistas; }
    public String getAreaCobertura() { return area_cobertura; }
    public int getTempoPreparacao() { return tempo_preparacao; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    public List atualizar_brigadista() {
        return null;
    }
    public List atualizar_localizacao() {
        return null;
    }

    public static void main(){
    }

    private static void requirePositive(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " deve ser maior que zero");
        }
    }

    private static void requireNonNegative(String field, int value) {
        if (value < 0) {
            throw new IllegalArgumentException(field + " nao pode ser negativo");
        }
    }

    private static void requireNonBlank(String field, String value) {
        if (value == null) {
            throw new NullPointerException(field + " nao pode ser nulo");
        }
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " nao pode ser vazio");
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