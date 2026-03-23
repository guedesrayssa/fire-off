package com.suzano.backend.resource.repository;

import com.suzano.backend.resource.entity.ResourceEntity;
import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio JPA para acesso a tabela de recursos.
 * <p>
 * Estende JpaRepository para operacoes CRUD basicas.
 * Metodos customizados seguem convencao de nomenclatura do Spring Data.
 *
 * @see ResourceEntity
 */
@Repository
public interface ResourceRepository extends JpaRepository<ResourceEntity, UUID> {

    /**
     * Busca recursos por base de atuacao.
     *
     * @param baseStationId UUID da base de atuacao
     * @return lista de recursos na base especificada
     */
    List<ResourceEntity> findByBaseStationId(UUID baseStationId);

    /**
     * Busca recursos por status operacional.
     *
     * @param status status operacional do recurso
     * @return lista de recursos com o status especificado
     */
    List<ResourceEntity> findByStatus(OperationalStatus status);

    /**
     * Busca recursos por tipo.
     *
     * @param type tipo de recurso (BRIGADE, TRUCK, VEHICLE_4X4, AIRCRAFT)
     * @return lista de recursos do tipo especificado
     */
    List<ResourceEntity> findByType(ResourceType type);

    /**
     * Busca recursos alocados a um incidente.
     *
     * @param incidentId UUID do incidente
     * @return lista de recursos alocados ao incidente
     */
    List<ResourceEntity> findByAssignedIncidentId(UUID incidentId);

    /**
     * Conta recursos por uma lista de status operacionais.
     *
     * @param statuses lista de status considerados
     * @return quantidade de recursos com qualquer um dos status informados
     */
    long countByStatusIn(List<OperationalStatus> statuses);

    /**
     * Busca todos os recursos disponiveis ordenados por nome.
     *
     * @return lista de recursos disponiveis
     */
    @Query("SELECT r FROM ResourceEntity r WHERE r.status = com.suzano.core.enums.OperationalStatus.AVAILABLE ORDER BY r.name")
    List<ResourceEntity> findAllAvailable();

    /**
     * TODO: Suportar filtrar por status de operacao (DISPATCHED, ON_SITE, RETURNING) e ordenar por prioridade.
     *
     * Busca recursos dentro de um raio a partir de um ponto.
     * Utiliza funcao ST_DWithin do PostGIS para calculo de distancia.
     *
     * @param latitude     latitude do ponto central
     * @param longitude    longitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @return lista de recursos dentro do raio
     */
    @Query(value = """
            SELECT * FROM resources
            WHERE ST_DWithin(
                location,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                :radiusMeters
            )
            """, nativeQuery = true)
    List<ResourceEntity> findWithinRadius(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters
    );
}
