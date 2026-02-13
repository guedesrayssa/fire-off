package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class UnidadeFlorestal {
    private int id;
    private String estado;
    private String nome;
    private List<Nucleo> nucleos;

    public UnidadeFlorestal(int id, String estado, String nome) {
        this.id = id;
        this.estado = estado;
        this.nome = nome;
        this.nucleos = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getEstado() { return estado; }
    public String getNome() { return nome; }
    public List<Nucleo> getNucleos() { return nucleos; }

    public void setId(int id) { this.id = id; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setNome(String nome) { this.nome = nome; }
    public void setNucleos(List<Nucleo> nucleos) { this.nucleos = nucleos; }

}