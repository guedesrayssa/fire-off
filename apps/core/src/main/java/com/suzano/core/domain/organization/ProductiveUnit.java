package com.suzano.core.domain.organization;

import com.suzano.core.domain.environmental.EnvironmentalInfo;
import com.suzano.core.geo.GeoPoint;

import java.util.Objects;
import java.util.UUID;

/**
 * Unidade Produtiva - Subdivisão de uma fazenda.
 * Representa uma área distinta dentro de uma fazenda, geralmente um talhão florestal específico.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class ProductiveUnit {

    private final String id;
    private String name;
    private String code;
    private GeoPoint location;
    private double areaHectares;
    private String vegetationType;
    private int plantingYear;
    private Farm farm;
    private EnvironmentalInfo environmentalInfo;

    /**
     * Cria uma nova Unidade Produtiva com as propriedades especificadas.
     *
     * @param id identificador único
     * @param name nome da unidade
     */
    public ProductiveUnit(String id, String name) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Cria uma nova Unidade Produtiva com UUID gerado automaticamente.
     *
     * @param name nome da unidade
     */
    public ProductiveUnit(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    /**
     * Retorna o identificador único.
     *
     * @return ID da unidade
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome da unidade.
     *
     * @return nome
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome da unidade.
     *
     * @param name novo nome
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Retorna o código da unidade produtiva.
     *
     * @return código
     */
    public String getCode() {
        return code;
    }

    /**
     * Define o código da unidade produtiva.
     *
     * @param code código
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Retorna a localização da unidade.
     *
     * @return ponto geográfico
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização da unidade.
     *
     * @param location ponto geográfico
     */
    public void setLocation(GeoPoint location) {
        this.location = location;
    }

    /**
     * Retorna a área em hectares.
     *
     * @return área em hectares
     */
    public double getAreaHectares() {
        return areaHectares;
    }

    /**
     * Define a área em hectares.
     *
     * @param areaHectares área em hectares (não negativa)
     */
    public void setAreaHectares(double areaHectares) {
        if (areaHectares < 0) {
            throw new IllegalArgumentException("Área não pode ser negativa");
        }
        this.areaHectares = areaHectares;
    }

    /**
     * Retorna o tipo de vegetação.
     *
     * @return tipo de vegetação
     */
    public String getVegetationType() {
        return vegetationType;
    }

    /**
     * Define o tipo de vegetação.
     *
     * @param vegetationType tipo de vegetação
     */
    public void setVegetationType(String vegetationType) {
        this.vegetationType = vegetationType;
    }

    /**
     * Retorna o ano de plantio.
     *
     * @return ano de plantio
     */
    public int getPlantingYear() {
        return plantingYear;
    }

    /**
     * Define o ano de plantio.
     *
     * @param plantingYear ano de plantio
     */
    public void setPlantingYear(int plantingYear) {
        this.plantingYear = plantingYear;
    }

    /**
     * Retorna a fazenda pai.
     *
     * @return fazenda
     */
    public Farm getFarm() {
        return farm;
    }

    /**
     * Define a fazenda pai. Chamado internamente por Farm.addProductiveUnit().
     *
     * @param farm fazenda pai
     */
    void setFarm(Farm farm) {
        this.farm = farm;
    }

    /**
     * Retorna as informações ambientais da unidade.
     *
     * @return informações ambientais ou null
     */
    public EnvironmentalInfo getEnvironmentalInfo() {
        return environmentalInfo;
    }

    /**
     * Define as informações ambientais da unidade.
     *
     * @param environmentalInfo informações ambientais
     */
    public void setEnvironmentalInfo(EnvironmentalInfo environmentalInfo) {
        this.environmentalInfo = environmentalInfo;
    }

    /**
     * Retorna o núcleo a que esta unidade produtiva pertence (via fazenda).
     *
     * @return núcleo ou null
     */
    public Nucleus getNucleus() {
        return farm != null ? farm.getNucleus() : null;
    }

    /**
     * Retorna a unidade florestal a que esta unidade produtiva pertence (via fazenda → núcleo).
     *
     * @return unidade florestal ou null
     */
    public ForestUnit getForestUnit() {
        Nucleus nucleus = getNucleus();
        return nucleus != null ? nucleus.getForestUnit() : null;
    }

    /**
     * Calcula a idade do talhão florestal em anos.
     *
     * @param currentYear ano atual
     * @return idade em anos, ou 0 se o ano de plantio não estiver definido
     */
    public int getForestAge(int currentYear) {
        return plantingYear > 0 ? currentYear - plantingYear : 0;
    }

    /**
     * Calcula a distância até outra unidade produtiva.
     *
     * @param other outra unidade produtiva
     * @return distância em quilômetros
     */
    public double distanceTo(ProductiveUnit other) {
        if (location == null || other.location == null) {
            throw new IllegalStateException("Ambas as unidades devem ter localização definida");
        }
        return location.distanceTo(other.location);
    }

    /**
     * Calcula o risco de incêndio baseado em fatores ambientais.
     * Retorna um valor de 0 (baixo risco) a 1 (alto risco).
     *
     * @return índice de risco de incêndio
     */
    public double calculateFireRisk() {
        if (environmentalInfo == null) {
            return 0.5; // Risco médio padrão se não houver dados
        }
        return environmentalInfo.calculateFireRiskIndex();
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

    @Override
    public String toString() {
        return String.format("ProductiveUnit[%s, %.2f ha, %s]", name, areaHectares, vegetationType);
    }
}
