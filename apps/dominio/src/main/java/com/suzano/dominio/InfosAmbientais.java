package com.suzano.dominio;

import java.time.LocalDateTime;

public class InfosAmbientais {
    private int id;
    private LocalDateTime data_coleta;
    private String bioma;
    private String topografia;
    private String historico_temperatura;
    private String historico_incendios;
    private String historico_chuvas;
    private double ima;
    private UnidadeProdutiva unidade_produtiva;

    public InfosAmbientais(int id, LocalDateTime data_coleta, String bioma, String topografia, String historico_temperatura, String historico_incendios, String historico_chuvas, double ima, UnidadeProdutiva unidade_produtiva) {
        this.id = id;
        this.data_coleta = data_coleta;
        this.bioma = bioma;
        this.topografia = topografia;
        this.historico_temperatura = historico_temperatura;
        this.historico_incendios = historico_incendios;
        this.historico_chuvas = historico_chuvas;
        this.ima = ima;
        this.unidade_produtiva = unidade_produtiva;
    }

    public int getId() { return id; }
    public LocalDateTime getDataColeta() { return data_coleta; }
    public String getBioma() { return bioma; }
    public String getTopografia() { return topografia; }
    public String getHistoricoTemperatura() { return historico_temperatura; }
    public String getHistoricoIncendios() { return historico_incendios; }
    public String getHistoricoChuvas() { return historico_chuvas; }
    public double getIma() { return ima; }
    public UnidadeProdutiva getUnidadeProdutiva() { return unidade_produtiva; }

    public void setId(int id) { this.id = id; }
    public void setDataColeta(LocalDateTime data_coleta) { this.data_coleta = data_coleta; }
    public void setBioma(String bioma) { this.bioma = bioma; }
    public void setTopografia(String topografia) { this.topografia = topografia; }
    public void setHistoricoTemperatura(String historico_temperatura) { this.historico_temperatura = historico_temperatura; }
    public void setHistoricoIncendios(String historico_incendios) { this.historico_incendios = historico_incendios; }
    public void setHistoricoChuvas(String historico_chuvas) { this.historico_chuvas = historico_chuvas; }
    public void setIma(double ima) { this.ima = ima; }
    public void setUnidadeProdutiva(UnidadeProdutiva unidade_produtiva) { this.unidade_produtiva = unidade_produtiva; }
}