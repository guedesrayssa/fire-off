package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Nucleo {
    private int id;
    private String nome;
    private UnidadeFlorestal unidade;
    private List<Fazenda> fazendas;

    public Nucleo(int id, String nome, UnidadeFlorestal unidade) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requireNonNull("unidade", unidade);
        this.id = id;
        this.nome = nome;
        this.unidade = unidade;
        this.fazendas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public UnidadeFlorestal getUnidade() { return unidade; }
    public List<Fazenda> getFazendas() { return fazendas; }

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