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

    /**
     * Cria uma nova estação base.
     *
     * @param id       identificador único da estação
     * @param location localização geográfica
     */
    public BaseStation(String id, GeoPoint location) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.location = Objects.requireNonNull(location, "Localização não pode ser nula");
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

}
