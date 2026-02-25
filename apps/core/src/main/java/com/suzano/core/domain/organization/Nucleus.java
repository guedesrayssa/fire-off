package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Núcleo - Unidades regionais dentro de uma unidade florestal.
 * Representa um agrupamento geográfico de fazendas sob gestão unificada.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class Nucleus {

    private final String id;
    private String name;
    private GeoPoint centerLocation;
    private double coverageRadiusKm;
    private ForestUnit forestUnit;
    private final List<Farm> farms;

    /**
     * Cria um novo Núcleo com as propriedades especificadas.
     *
     * @param id identificador único
     * @param name nome do núcleo
     */
    public Nucleus(String id, String name) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.farms = new ArrayList<>();
    }

    /**
     * Cria um novo Núcleo com UUID gerado automaticamente.
     *
     * @param name nome do núcleo
     */
    public Nucleus(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    /**
     * Retorna o identificador único.
     *
     * @return ID do núcleo
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome do núcleo.
     *
     * @return nome
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome do núcleo.
     *
     * @param name novo nome
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
    }

    /**
     * Retorna a localização central do núcleo.
     *
     * @return ponto geográfico central
     */
    public GeoPoint getCenterLocation() {
        return centerLocation;
    }

    /**
     * Define a localização central do núcleo.
     *
     * @param centerLocation ponto geográfico central
     */
    public void setCenterLocation(GeoPoint centerLocation) {
        this.centerLocation = centerLocation;
    }

    /**
     * Retorna o raio de cobertura em quilômetros.
     *
     * @return raio em km
     */
    public double getCoverageRadiusKm() {
        return coverageRadiusKm;
    }

    /**
     * Define o raio de cobertura em quilômetros.
     *
     * @param coverageRadiusKm raio em km (não negativo)
     */
    public void setCoverageRadiusKm(double coverageRadiusKm) {
        if (coverageRadiusKm < 0) {
            throw new IllegalArgumentException("Raio de cobertura não pode ser negativo");
        }
        this.coverageRadiusKm = coverageRadiusKm;
    }

    /**
     * Retorna a unidade florestal pai.
     *
     * @return unidade florestal
     */
    public ForestUnit getForestUnit() {
        return forestUnit;
    }

    /**
     * Define a unidade florestal pai. Chamado internamente por ForestUnit.addNucleus().
     *
     * @param forestUnit unidade florestal pai
     */
    void setForestUnit(ForestUnit forestUnit) {
        this.forestUnit = forestUnit;
    }

    /**
     * Retorna uma visão imutável das fazendas neste núcleo.
     *
     * @return lista de fazendas
     */
    public List<Farm> getFarms() {
        return Collections.unmodifiableList(farms);
    }

    /**
     * Adiciona uma fazenda a este núcleo.
     *
     * @param farm fazenda a adicionar
     */
    public void addFarm(Farm farm) {
        Objects.requireNonNull(farm, "Fazenda não pode ser nula");
        if (!farms.contains(farm)) {
            farms.add(farm);
            farm.setNucleus(this);
        }
    }

    /**
     * Remove uma fazenda deste núcleo.
     *
     * @param farm fazenda a remover
     * @return true se removida com sucesso
     */
    public boolean removeFarm(Farm farm) {
        if (farms.remove(farm)) {
            farm.setNucleus(null);
            return true;
        }
        return false;
    }

    /**
     * Retorna a área total de todas as fazendas neste núcleo.
     *
     * @return área total em hectares
     */
    public double getTotalAreaHectares() {
        return farms.stream()
                .mapToDouble(Farm::getAreaHectares)
                .sum();
    }

    /**
     * Retorna o número total de unidades produtivas em todas as fazendas.
     *
     * @return contagem de unidades produtivas
     */
    public int getTotalProductiveUnitCount() {
        return farms.stream()
                .mapToInt(f -> f.getProductiveUnits().size())
                .sum();
    }

    /**
     * Busca uma fazenda pelo nome.
     *
     * @param name nome da fazenda
     * @return fazenda encontrada ou null
     */
    public Farm findFarmByName(String name) {
        return farms.stream()
                .filter(f -> f.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Verifica se um ponto está dentro da área de cobertura deste núcleo.
     *
     * @param point ponto a verificar
     * @return true se dentro da cobertura
     */
    public boolean isWithinCoverage(GeoPoint point) {
        if (centerLocation == null || coverageRadiusKm <= 0) {
            return false;
        }
        return centerLocation.isWithin(point, coverageRadiusKm);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Nucleus that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Nucleus[%s, fazendas=%d]", name, farms.size());
    }
}
