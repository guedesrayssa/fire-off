package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;

import java.util.Objects;
import java.util.Random;

/**
 * Unidade Produtiva - Subdivisão de uma fazenda.
 * Representa uma área distinta dentro de uma fazenda, geralmente um talhão florestal específico.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class ProductiveUnit {

    // Por enquanto o int é gerado aleatoriamente, mas num cenário real isso seria gerenciado por um sistema de persistência
    // por exemplo o AUTO_INCREMENT do banco de dados.
    private final int id;
    private String name;
    private String code;
    private GeoPoint location;
    private double areaHectares;
    private Farm farm;

    /**
     * Cria uma nova Unidade Produtiva com as propriedades especificadas.
     *
     * @param id   identificador único
     * @param name nome da unidade
     */
    public ProductiveUnit(int id, String name) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Cria uma nova Unidade Produtiva com UUID gerado automaticamente.
     *
     * @param name nome da unidade
     */
    public ProductiveUnit(String name) {
        this(new Random().nextInt(100000), name);
    }

    /**
     * Retorna o identificador único da unidade produtiva.
     *
     * @return identificador único
     */
    public int getId() {
        return id;
    }

    /**
     * Retorna o nome da unidade produtiva.
     *
     * @return nome da unidade
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome da unidade produtiva.
     *
     * @param name novo nome da unidade
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retorna o código identificador da unidade produtiva (ex: "SM-A1").
     *
     * @return código da unidade, ou null se não definido
     */
    public String getCode() {
        return code;
    }

    /**
     * Define o código identificador da unidade produtiva.
     *
     * @param code código da unidade (ex: "SM-A1")
     * @throws NullPointerException se o código for nulo
     */
    public void setCode(String code) {
        Objects.requireNonNull(code, "Código não pode ser nulo");
        this.code = code;
    }

    /**
     * Retorna a localização geográfica da unidade produtiva.
     *
     * @return ponto geográfico da localização, ou null se não definido
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização geográfica da unidade produtiva.
     *
     * @param location ponto geográfico da localização
     * @throws NullPointerException se a localização for nula
     */
    public void setLocation(GeoPoint location) {
        Objects.requireNonNull(location, "Localização não pode ser nula");
        this.location = location;
    }

    /**
     * Retorna a área da unidade produtiva em hectares.
     *
     * @return área em hectares
     */
    public double getAreaHectares() {
        return areaHectares;
    }

    /**
     * Define a área da unidade produtiva em hectares.
     *
     * @param areaHectares área em hectares (deve ser >= 0)
     * @throws IllegalArgumentException se a área for negativa
     */
    public void setAreaHectares(double areaHectares) {
        if (areaHectares < 0) {
            throw new IllegalArgumentException("Área em hectares não pode ser negativa");
        }

        this.areaHectares = areaHectares;
    }

    /**
     * Retorna a fazenda à qual esta unidade produtiva pertence.
     *
     * @return fazenda pai, ou null se não associada
     */
    public Farm getFarm() {
        return farm;
    }

    /**
     * Define a fazenda pai. Usado internamente por Farm.addProductiveUnit().
     *
     * @param farm fazenda pai
     */
    void setFarm(Farm farm) {
        Objects.requireNonNull(farm, "Fazenda não pode ser nula");
        this.farm = farm;
    }

    /**
     * Calcula a distância até outra unidade produtiva.
     *
     * @param other outra unidade produtiva
     * @return distância em quilômetros
     */
    public double distanceTo(ProductiveUnit other) {
        Objects.requireNonNull(other, "Unidade produtiva de destino não pode ser nula");
        Objects.requireNonNull(this.location, "Localização da unidade produtiva atual não pode ser nula");
        Objects.requireNonNull(other.location, "Localização da unidade produtiva de destino não pode ser nula");

        return location.distanceTo(other.location);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductiveUnit that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
