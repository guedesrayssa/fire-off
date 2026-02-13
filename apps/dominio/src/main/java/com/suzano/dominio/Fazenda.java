package com.suzano.dominio;

import java.util.ArrayList;
import java.util.List;

public class Fazenda {

    private int id;
    private String nome;
    private String cnpj;
    private String endereco;
    private String municipio;
    private Nucleo nucleo;
    private List<UnidadeProdutiva> unidades_produtivas;

    public Fazenda(int id, String nome, String cnpj, String endereco, String municipio, Nucleo nucleo) {
        this.id = id;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.municipio = municipio;
        this.nucleo = nucleo;
        this.unidades_produtivas = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public String getEndereco() { return endereco; }
    public String getMunicipio() { return municipio; }
    public Nucleo getNucleo() { return nucleo; }
    public List<UnidadeProdutiva> getUnidadesProdutivas() { return unidades_produtivas; }

    public void setId(int id) { this.id = id; }
    public void setNome(String nome) { this.nome = nome; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
    public void setNucleo(Nucleo nucleo) { this.nucleo = nucleo; }
    public void setUnidadesProdutivas(List<UnidadeProdutiva> unidades_produtivas) { this.unidades_produtivas = unidades_produtivas; }
}
