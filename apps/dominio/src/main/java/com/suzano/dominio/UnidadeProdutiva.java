package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class UnidadeProdutiva {
    private int id;
    private String nome;
    private Fazenda fazenda;
    private List<InfosAmbientais> infosAmbientais;
    private List<Foco> focos;

    public UnidadeProdutiva(int id, String nome, Fazenda fazenda) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requireNonNull("fazenda", fazenda);
        this.id = id;
        this.nome = nome;
        this.fazenda = fazenda;
        this.infosAmbientais = new ArrayList<>();
        this.focos = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Fazenda getFazenda() { return fazenda; }
    public List<InfosAmbientais> getInfosAmbientais() { return infosAmbientais; }
    public List<Foco> getFocos() { return focos; }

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