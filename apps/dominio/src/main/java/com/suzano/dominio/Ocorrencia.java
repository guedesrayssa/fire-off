package com.suzano.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ocorrencia {
    private int id;
    private String nome;
    private String status;
    private LocalDateTime iniciado_em;
    private LocalDateTime encerrado_em;
    private int count_reports;
    private double latitude;
    private double longitude;
    private String nivel;
    private int id_fazenda;
    private List<Integer> id_focos;
    private List<Integer> id_reports;

    public Ocorrencia(int id, String nome, String status, LocalDateTime iniciado_em, int count_reports, double latitude, double longitude, String nivel, int id_fazenda) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requireNonBlank("status", status);
        requireNonNull("iniciado_em", iniciado_em);
        requireNonNegative("count_reports", count_reports);
        requireLatitude(latitude);
        requireLongitude(longitude);
        requireNonBlank("nivel", nivel);
        requirePositive("id_fazenda", id_fazenda);
        this.id = id;
        this.nome = nome;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.count_reports = count_reports;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.id_fazenda = id_fazenda;
        this.id_focos = new ArrayList<>();
        this.id_reports = new ArrayList<>();
    }

    public int calcularDistancia() {
        return 0;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getStatus() { return status; }
    public LocalDateTime getIniciadoEm() { return iniciado_em; }
    public LocalDateTime getEncerradoEm() { return encerrado_em; }
    public int getCountReports() { return count_reports; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getNivel() { return nivel; }
    public int getIdFazenda() { return id_fazenda; }
    public List<Integer> getIdFocos() { return id_focos; }
    public List<Integer> getIdReports() { return id_reports; }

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

    private static void requireNonNull(String field, Object value) {
        if (value == null) {
            throw new NullPointerException(field + " nao pode ser nulo");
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