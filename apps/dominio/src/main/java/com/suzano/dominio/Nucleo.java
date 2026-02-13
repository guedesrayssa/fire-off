package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Nucleo {
    private int id;
    private String nome;
    private int id_unidade_florestal;
    private List<Integer> id_fazendas;

    public Nucleo(int id, String nome, int id_unidade_florestal) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requirePositive("id_unidade_florestal", id_unidade_florestal);
        this.id = id;
        this.nome = nome;
        this.id_unidade_florestal = id_unidade_florestal;
        this.id_fazendas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getIdUnidadeFlorestal() { return id_unidade_florestal; }
    public List<Integer> getIdFazendas() { return id_fazendas; }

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