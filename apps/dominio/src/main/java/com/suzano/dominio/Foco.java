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
    private UnidadeProdutiva unidade_produtiva;
    private List<Recurso> recursos_atendimento;

    public Foco(int id, double latitude, double longitude, String nivel, Status status, LocalDateTime iniciado_em, String tipo_de_incendio, UnidadeProdutiva unidade_produtiva) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.finalizado_em = null;
        this.tipo_de_incendio = tipo_de_incendio;
        this.unidade_produtiva = unidade_produtiva;
        this.recursos_atendimento = new ArrayList<>();
    }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getNivel() { return nivel; }
    public Status getStatus() { return status; }
    public LocalDateTime getIniciadoEm() { return iniciado_em; }
    public LocalDateTime getFinalizadoEm() { return finalizado_em; }
    public String getTipoDeIncendio() { return tipo_de_incendio; }
    public UnidadeProdutiva getUnidadeProdutiva() { return unidade_produtiva; }
    public List<Recurso> getRecursosAtendimento() { return recursos_atendimento; }

    public void setId(int id) { this.id = id; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public void setStatus(Status status) { this.status = status; }
    public void setIniciadoEm(LocalDateTime iniciado_em) { this.iniciado_em = iniciado_em; }
    public void setFinalizadoEm(LocalDateTime finalizado_em) { this.finalizado_em = finalizado_em; }
    public void setTipoDeIncendio(String tipo_de_incendio) { this.tipo_de_incendio = tipo_de_incendio; }
    public void setUnidadeProdutiva(UnidadeProdutiva unidade_produtiva) { this.unidade_produtiva = unidade_produtiva; }
    public void setRecursosAtendimento(List<Recurso> recursos_atendimento) { this.recursos_atendimento = recursos_atendimento; }

    public Status atualizar_status(Status novoStatus) {
        this.status = novoStatus;
        if (novoStatus == Status.ENCERRADO && this.finalizado_em == null) {
            this.finalizado_em = LocalDateTime.now();
        }
        return this.status;
    }

}