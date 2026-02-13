package com.suzano.dominio;

public class Recurso {
    private int id_recurso;
    private int brigadistas;
    private String area_cobertura;
    private int tempo_preparacao;
    private double latitude;
    private double longitude;

    public Recurso(int id_recurso, int brigadistas, String area_cobertura, int tempo_preparacao, double latitude, double longitude) {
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

    public void setIdRecurso(int id_recurso) { this.id_recurso = id_recurso; }
    public void setBrigadistas(int brigadistas) { this.brigadistas = brigadistas; }
    public void setAreaCobertura(String area_cobertura) { this.area_cobertura = area_cobertura; }
    public void setTempoPreparacao(int tempo_preparacao) { this.tempo_preparacao = tempo_preparacao; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public static void main(){
    }

}