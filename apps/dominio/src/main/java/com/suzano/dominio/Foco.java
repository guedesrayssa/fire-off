package com.suzano.dominio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Foco {
    public enum Status {
        INICIADO("iniciado"),
        EM_ATENDIMENTO("em atendimento"),
        ENCERRADO("encerrado");

        private final String descricao;

        Status(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    private int id;
    private double latitude;
    private double longitude;
    private String nivel;
    private Status status;
    private LocalDateTime iniciado_em;
    private LocalDateTime finalizado_em;
    private String tipo_de_incendio;
    private int id_unidade_produtiva;
    private List<Integer> id_recursos_atendimento;

    public Foco(int id, double latitude, double longitude, String nivel, Status status, LocalDateTime iniciado_em, String tipo_de_incendio, int id_unidade_produtiva) {
        requirePositive("id", id);
        requireLatitude(latitude);
        requireLongitude(longitude);
        requireNonBlank("nivel", nivel);
        requireNonNull("status", status);
        requireNonNull("iniciado_em", iniciado_em);
        requireNonBlank("tipo_de_incendio", tipo_de_incendio);
        requirePositive("id_unidade_produtiva", id_unidade_produtiva);
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.finalizado_em = null;
        this.tipo_de_incendio = tipo_de_incendio;
        this.id_unidade_produtiva = id_unidade_produtiva;
        this.id_recursos_atendimento = new ArrayList<>();
    }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getNivel() { return nivel; }
    public Status getStatus() { return status; }
    public LocalDateTime getIniciadoEm() { return iniciado_em; }
    public LocalDateTime getFinalizadoEm() { return finalizado_em; }
    public String getTipoDeIncendio() { return tipo_de_incendio; }
    public int getIdUnidadeProdutiva() { return id_unidade_produtiva; }
    public List<Integer> getIdRecursosAtendimento() { return id_recursos_atendimento; }

    public Status atualizar_status(Status novoStatus) {
        requireNonNull("novoStatus", novoStatus);
        this.status = novoStatus;
        if (novoStatus == Status.ENCERRADO && this.finalizado_em == null) {
            this.finalizado_em = LocalDateTime.now();
        }
        return this.status;
    }

    private static void requirePositive(String field, int value) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " deve ser maior que zero");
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