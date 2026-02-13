package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class UnidadeProdutiva {
    private int id;
    private String nome;
    private Fazenda fazenda;
    private List<InfosAmbientais> infos_ambientais;
    private List<Foco> focos;

    public UnidadeProdutiva(int id, String nome, Fazenda fazenda) {
        this.id = id;
        this.nome = nome;
        this.fazenda = fazenda;
        this.infos_ambientais = new ArrayList<>();
        this.focos = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Fazenda getFazenda() { return fazenda; }
    public List<InfosAmbientais> getInfosAmbientais() { return infos_ambientais; }
    public List<Foco> getFocos() { return focos; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setFazenda(Fazenda fazenda) { this.fazenda = fazenda; }
    public void setInfosAmbientais(List<InfosAmbientais> infos_ambientais) { this.infos_ambientais = infos_ambientais; }
    public void setFocos(List<Foco> focos) { this.focos = focos; }

}