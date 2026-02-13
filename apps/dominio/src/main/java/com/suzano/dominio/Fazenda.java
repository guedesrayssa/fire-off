package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Fazenda {

    private int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private int id_nucleo;
    private List<Integer> id_unidades_produtivas;

    public Fazenda(int id, String nome, String cnpj, String endereco, int id_nucleo) {
        requirePositive("id", id);
        requireNonBlank("nome", nome);
        requireNonBlank("cnpj", cnpj);
        requireNonBlank("endereco", endereco);
        requirePositive("id_nucleo", id_nucleo);
        this.id = id;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.id_nucleo = id_nucleo;
        this.id_unidades_produtivas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public String getEndereco() { return endereco; }
    public int getIdNucleo() { return id_nucleo; }
    public List<Integer> getIdUnidadesProdutivas() { return id_unidades_produtivas; }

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
