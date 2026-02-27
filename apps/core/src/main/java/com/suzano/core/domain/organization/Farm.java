package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;

import java.util.*;

/**
 * Fazenda - Propriedade individual dentro de um núcleo.
 * Representa uma parcela de terra distinta usada para manejo florestal.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class Farm {

    // Por enquanto o int é gerado aleatoriamente, mas num cenário real isso seria gerenciado por um sistema de persistência
    // por exemplo o AUTO_INCREMENT do banco de dados.
    private final int id;
    private String name;
    private GeoPoint location;
    private double areaHectares;
    private String registrationCode;
    private Nucleus nucleus;
    private final List<ProductiveUnit> productiveUnits;

    /**
     * Cria uma nova Fazenda com as propriedades especificadas.
     *
     * @param id   identificador único
     * @param name nome da fazenda
     */
    public Farm(int id, String name) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.productiveUnits = new ArrayList<>();
    }

    /**
     * Cria uma nova Fazenda com UUID gerado automaticamente.
     *
     * @param name nome da fazenda
     */
    public Farm(String name) {
        this(new Random().nextInt(100000), name);
    }

    /**
     * Retorna o identificador único.
     *
     * @return ID da fazenda
     */
    public int getId() {
        return id;
    }

    /**
     * Retorna o nome da fazenda.
     *
     * @return nome
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome da fazenda.
     *
     * @param name novo nome
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Retorna a localização da fazenda.
     *
     * @return ponto geográfico
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização da fazenda.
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
     * Retorna o código de registro (CNPJ ou matrícula).
     *
     * @return código de registro
     */
    public String getRegistrationCode() {
        return registrationCode;
    }

    /**
     * Define o código de registro.
     *
     * @param registrationCode código de registro
     */
    public void setRegistrationCode(String registrationCode) {
        this.registrationCode = registrationCode;
    }

    /**
     * Retorna o núcleo pai.
     *
     * @return núcleo
     */
    public Nucleus getNucleus() {
        return nucleus;
    }

    /**
     * Define o núcleo pai. Chamado internamente por Nucleus.addFarm().
     *
     * @param nucleus núcleo pai
     */
    void setNucleus(Nucleus nucleus) {
        this.nucleus = nucleus;
    }

    /**
     * Retorna uma visão imutável das unidades produtivas nesta fazenda.
     *
     * @return lista de unidades produtivas
     */
    public List<ProductiveUnit> getProductiveUnits() {
        return Collections.unmodifiableList(productiveUnits);
    }

    /**
     * Adiciona uma unidade produtiva a esta fazenda.
     *
     * @param unit unidade produtiva a adicionar
     */
    public void addProductiveUnit(ProductiveUnit unit) {
        Objects.requireNonNull(unit, "Unidade produtiva não pode ser nula");
        if (!productiveUnits.contains(unit)) {
            productiveUnits.add(unit);
            unit.setFarm(this);
        }
    }

    /**
     * Busca uma unidade produtiva pelo nome.
     *
     * @param name nome da unidade
     * @return unidade produtiva encontrada ou null
     */
    public ProductiveUnit findProductiveUnitByName(String name) {
        return productiveUnits.stream()
                .filter(u -> u.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Retorna a unidade florestal a que esta fazenda pertence (via núcleo).
     *
     * @return unidade florestal ou null
     */
    public ForestUnit getForestUnit() {
        return nucleus != null ? nucleus.getForestUnit() : null;
    }

    /**
     * Calcula a distância até outra fazenda.
     *
     * @param other outra fazenda
     * @return distância em quilômetros
     */
    public double distanceTo(Farm other) {
        if (location == null || other.location == null) {
            throw new IllegalStateException("Ambas as fazendas devem ter localização definida");
        }
        return location.distanceTo(other.location);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Farm that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
