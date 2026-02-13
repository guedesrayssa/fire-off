package com.suzano.dominio;

import java.time.LocalDateTime;

public class Report {
    private int id;
    private String tipo;
    private LocalDateTime timestamp;
    private Ocorrencia ocorrencia;

    public Report(int id, String tipo, LocalDateTime timestamp, Ocorrencia ocorrencia) {
        this.id = id;
        this.tipo = tipo;
        this.timestamp = timestamp;
        this.ocorrencia = ocorrencia;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public Ocorrencia getOcorrencia() { return ocorrencia; }

    public void setId(int id) { this.id = id; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setOcorrencia(Ocorrencia ocorrencia) { this.ocorrencia = ocorrencia; }
}