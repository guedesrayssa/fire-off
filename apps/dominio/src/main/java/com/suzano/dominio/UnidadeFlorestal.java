package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class UnidadeFlorestal {
    private int id;
    private String estado;
    private String nome;
    private List<Integer> id_nucleos;

    public UnidadeFlorestal(int id, String estado, String nome) {
        requirePositive("id", id);
        requireNonBlank("estado", estado);
        requireNonBlank("nome", nome);
        this.id = id;
        this.estado = estado;
        this.nome = nome;
        this.id_nucleos = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getEstado() { return estado; }
    public String getNome() { return nome; }
    public List<Integer> getIdNucleos() { return id_nucleos; }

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