package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class UnidadeProdutiva {
    private int id;
    private String nome;
    private int id_fazenda;
    private List<Integer> id_infos_ambientais;
    private List<Integer> id_focos;

    public UnidadeProdutiva(int id, String nome, int id_fazenda) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requirePositive("id_fazenda", id_fazenda);
        this.id = id;
        this.nome = nome;
        this.id_fazenda = id_fazenda;
        this.id_infos_ambientais = new ArrayList<>();
        this.id_focos = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getIdFazenda() { return id_fazenda; }
    public List<Integer> getIdInfosAmbientais() { return id_infos_ambientais; }
    public List<Integer> getIdFocos() { return id_focos; }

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
}