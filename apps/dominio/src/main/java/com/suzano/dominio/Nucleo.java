package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Nucleo {
    private int id;
    private String nome;
    private UnidadeFlorestal unidade_florestal;
    private List<Fazenda> fazendas;

    public Nucleo(int id, String nome, UnidadeFlorestal unidade_florestal) {
        this.id = id;
        this.nome = nome;
        this.unidade_florestal = unidade_florestal;
        this.fazendas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public UnidadeFlorestal getUnidadeFlorestal() { return unidade_florestal; }
    public List<Fazenda> getFazendas() { return fazendas; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setUnidadeFlorestal(UnidadeFlorestal unidade_florestal) { this.unidade_florestal = unidade_florestal; }
    public void setFazendas(List<Fazenda> fazendas) { this.fazendas = fazendas; }

}