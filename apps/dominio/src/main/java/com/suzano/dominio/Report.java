package com.suzano.dominio;

import java.time.LocalDateTime;

public class Report {
    private int id;
    private String tipo;
    private LocalDateTime timestamp;
    private Ocorrencia ocorrencia;

    public Report(int id, String tipo, LocalDateTime timestamp, Ocorrencia ocorrencia) {
        requirePositive("id", id);
        requireNonBlank("tipo", tipo);
        requireNonNull("timestamp", timestamp);
        requireNonNull("ocorrencia", ocorrencia);
        this.id = id;
        this.tipo = tipo;
        this.timestamp = timestamp;
        this.ocorrencia = ocorrencia;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Ocorrencia getOcorrencia() { return ocorrencia; }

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
}