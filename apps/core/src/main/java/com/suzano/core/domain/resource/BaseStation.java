package com.suzano.core.domain.resource;

import com.suzano.core.geo.GeoPoint;

import java.util.Objects;
import java.util.UUID;

/**
 * Estação base física onde recursos podem estar localizados.
 * <p>
 * Representa uma instalação fixa como uma torre de vigilância, quartel de bombeiros
 * ou ponto de apoio operacional. Serve apenas como referência geográfica, não
 * mantém uma lista de recursos associados.
 * <p>
 * Para agrupar recursos dinamicamente antes de executar o algoritmo de alocação,
 * use {@link DynamicResourceCluster}.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class BaseStation {

    private final String id;
    private String name;
    private GeoPoint location;
    private double coverageRadiusKm;
    private boolean active;
    private String notes;

    /**
     * Cria uma nova estação base.
     *
     * @param id identificador único da estação
     * @param location localização geográfica
     */
    public BaseStation(String id, GeoPoint location) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.location = Objects.requireNonNull(location, "Localização não pode ser nula");
        this.active = true;
    }

    /**
     * Cria uma nova estação base com UUID gerado automaticamente.
     *
     * @param location localização geográfica
     */
    public BaseStation(GeoPoint location) {
        this(UUID.randomUUID().toString(), location);
    }

    /**
     * Retorna o identificador único da estação.
     *
     * @return ID da estação
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o nome da estação.
     *
     * @return nome ou null
     */
    public String getName() {
        return name;
    }

    /**
     * Define o nome da estação.
     *
     * @param name nome da estação
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retorna a localização geográfica da estação.
     *
     * @return ponto geográfico
     */
    public GeoPoint getLocation() {
        return location;
    }

    /**
     * Define a localização geográfica da estação.
     *
     * @param location ponto geográfico
     */
    public void setLocation(GeoPoint location) {
        this.location = Objects.requireNonNull(location, "Localização não pode ser nula");
    }

    /**
     * Retorna o raio de cobertura da estação em quilômetros.
     *
     * @return raio em km
     */
    public double getCoverageRadiusKm() {
        return coverageRadiusKm;
    }

    /**
     * Define o raio de cobertura da estação.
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
     * Verifica se a estação está ativa.
     *
     * @return true se ativa
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Define se a estação está ativa.
     *
     * @param active true para ativar
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Retorna notas adicionais sobre a estação.
     *
     * @return notas ou null
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Define notas adicionais sobre a estação.
     *
     * @param notes notas
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Verifica se um ponto está dentro da área de cobertura desta estação.
     *
     * @param point ponto a verificar
     * @return true se dentro da cobertura
     */
    public boolean isWithinCoverage(GeoPoint point) {
        if (coverageRadiusKm <= 0) {
            return false;
        }
        return location.isWithin(point, coverageRadiusKm);
    }

    /**
     * Calcula a distância até um ponto.
     *
     * @param point ponto de destino
     * @return distância em km
     */
    public double distanceTo(GeoPoint point) {
        return location.distanceTo(point);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseStation that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("BaseStation[%s, %s]",
                name != null ? name : id.substring(0, Math.min(8, id.length())),
                active ? "ativa" : "inativa");
    }
}
