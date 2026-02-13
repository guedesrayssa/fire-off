package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Fazenda {

    private int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private Nucleo nucleo;
    private List<UnidadeProdutiva> unidadesProdutivas;

    public Fazenda(int id, String nome, String cnpj, String endereco, Nucleo nucleo) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requireNonBlank("cnpj", cnpj);
        requireNonBlank("endereco", endereco);
        requireNonNull("nucleo", nucleo);
        this.id = id;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.nucleo = nucleo;
        this.unidadesProdutivas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public String getEndereco() { return endereco; }
    public Nucleo getNucleo() { return nucleo; }
    public List<UnidadeProdutiva> getUnidadesProdutivas() { return unidadesProdutivas; }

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
