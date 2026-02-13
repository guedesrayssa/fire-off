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
    private Fazenda fazenda;
    private List<Foco> focos;
    private List<Report> reports;

    public Ocorrencia(int id, String nome, String status, LocalDateTime iniciado_em, int count_reports, double latitude, double longitude, String nivel, Fazenda fazenda) {
        this.id = id;
        this.nome = nome;
        this.status = status;
        this.iniciado_em = iniciado_em;
        this.count_reports = count_reports;
        this.latitude = latitude;
        this.longitude = longitude;
        this.nivel = nivel;
        this.fazenda = fazenda;
        this.focos = new ArrayList<>();
        this.reports = new ArrayList<>();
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
    public Fazenda getFazenda() { return fazenda; }
    public List<Foco> getFocos() { return focos; }
    public List<Report> getReports() { return reports; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setStatus(String status) { this.status = status; }
    public void setIniciadoEm(LocalDateTime iniciado_em) { this.iniciado_em = iniciado_em; }
    public void setEncerradoEm(LocalDateTime encerrado_em) { this.encerrado_em = encerrado_em; }
    public void setCountReports(int count_reports) { this.count_reports = count_reports; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public void setFazenda(Fazenda fazenda) { this.fazenda = fazenda; }
    public void setFocos(List<Foco> focos) { this.focos = focos; }
    public void setReports(List<Report> reports) { this.reports = reports; }

}