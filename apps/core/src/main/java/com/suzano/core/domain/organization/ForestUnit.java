package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Unidade Florestal - Raiz organizacional em nível estadual.
 * Representa a unidade de gestão florestal da Suzano no nível regional/estadual.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
public class ForestUnit {

    private final String id;
    private String name;
    private String state;
    private GeoPoint centerLocation;
    private double totalAreaHectares;
    private final List<Nucleus> nuclei;

    /**
     * Cria uma nova UnidadeFlorestal com as propriedades especificadas.
     *
     * @param id identificador único
     * @param name nome da unidade
     * @param state estado da federação
     */
    public ForestUnit(String id, String name, String state) {
        this.id = Objects.requireNonNull(id, "ID não pode ser nulo");
        this.name = Objects.requireNonNull(name, "Nome não pode ser nulo");
        this.state = state;
        this.nuclei = new ArrayList<>();
    }

    /**
     * Cria uma nova UnidadeFlorestal com UUID gerado automaticamente.
     *
     * @param name nome da unidade
     * @param state estado da federação
     */
    public ForestUnit(String name, String state) {
        this(UUID.randomUUID().toString(), name, state);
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
     * Retorna o estado da federação.
     *
     * @return sigla do estado (ex: SP, MG)
     */
    public String getState() {
        return state;
    }

    /**
     * Define o estado da federação.
     *
     * @param state sigla do estado
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Retorna a localização central da unidade.
     *
     * @return ponto geográfico central
     */
    public GeoPoint getCenterLocation() {
        return centerLocation;
    }

    /**
     * Define a localização central da unidade.
     *
     * @param centerLocation ponto geográfico central
     */
    public void setCenterLocation(GeoPoint centerLocation) {
        this.centerLocation = centerLocation;
    }

    /**
     * Retorna a área total em hectares.
     *
     * @return área em hectares
     */
    public double getTotalAreaHectares() {
        return totalAreaHectares;
    }

    /**
     * Define a área total em hectares.
     *
     * @param totalAreaHectares área em hectares (não negativa)
     */
    public void setTotalAreaHectares(double totalAreaHectares) {
        if (totalAreaHectares < 0) {
            throw new IllegalArgumentException("Área não pode ser negativa");
        }
        this.totalAreaHectares = totalAreaHectares;
    }

    /**
     * Retorna uma visão imutável dos núcleos desta unidade florestal.
     *
     * @return lista de núcleos
     */
    public List<Nucleus> getNuclei() {
        return Collections.unmodifiableList(nuclei);
    }

    /**
     * Adiciona um núcleo a esta unidade florestal.
     *
     * @param nucleus núcleo a adicionar
     */
    public void addNucleus(Nucleus nucleus) {
        Objects.requireNonNull(nucleus, "Núcleo não pode ser nulo");
        if (!nuclei.contains(nucleus)) {
            nuclei.add(nucleus);
            nucleus.setForestUnit(this);
        }
    }

    /**
     * Remove um núcleo desta unidade florestal.
     *
     * @param nucleus núcleo a remover
     * @return true se removido com sucesso
     */
    public boolean removeNucleus(Nucleus nucleus) {
        if (nuclei.remove(nucleus)) {
            nucleus.setForestUnit(null);
            return true;
        }
        return false;
    }

    /**
     * Retorna o número total de fazendas em todos os núcleos.
     *
     * @return contagem de fazendas
     */
    public int getTotalFarmCount() {
        return nuclei.stream()
                .mapToInt(n -> n.getFarms().size())
                .sum();
    }

    /**
     * Retorna o número total de unidades produtivas em todas as fazendas.
     *
     * @return contagem de unidades produtivas
     */
    public int getTotalProductiveUnitCount() {
        return nuclei.stream()
                .flatMap(n -> n.getFarms().stream())
                .mapToInt(f -> f.getProductiveUnits().size())
                .sum();
    }

    /**
     * Busca um núcleo pelo nome.
     *
     * @param name nome do núcleo
     * @return núcleo encontrado ou null
     */
    public Nucleus findNucleusByName(String name) {
        return nuclei.stream()
                .filter(n -> n.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ForestUnit that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("ForestUnit[%s, %s, nucleos=%d]", name, state, nuclei.size());
    }
}
