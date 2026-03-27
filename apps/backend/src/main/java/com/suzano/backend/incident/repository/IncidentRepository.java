package com.suzano.backend.incident.repository;

import com.suzano.backend.incident.entity.IncidentEntity;
import com.suzano.core.enums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio JPA para acesso a tabela de incidentes.
 * <p>
 * Estende JpaRepository para operacoes CRUD basicas.
 * Metodos customizados seguem convencao de nomenclatura do Spring Data.
 *
 * @see IncidentEntity
 */
@Repository
public interface IncidentRepository extends JpaRepository<IncidentEntity, UUID> {

    @Override
    @Query("SELECT i FROM IncidentEntity i LEFT JOIN FETCH i.productiveUnit")
    List<IncidentEntity> findAll();

    /**
     * Busca incidentes por status.
     *
     * @param status status do incidente
     * @return lista de incidentes com o status especificado
     */
    List<IncidentEntity> findByStatus(IncidentStatus status);

    /**
     * Busca incidentes por nivel de severidade.
     *
     * @param level nivel (1 a 5)
     * @return lista de incidentes com o nivel especificado
     */
    List<IncidentEntity> findByLevel(Integer level);

    /**
     * Busca incidentes com nivel igual ou maior ao especificado.
     *
     * @param level nivel minimo
     * @return lista de incidentes ordenada por nivel decrescente
     */
    List<IncidentEntity> findByLevelGreaterThanEqualOrderByLevelDesc(Integer level);

    /**
     * Busca incidentes nao confirmados (possiveis falsos positivos).
     *
     * @return lista de incidentes nao confirmados
     */
    List<IncidentEntity> findByConfirmedFalse();

    /**
     * Busca todos os incidentes ativos (nao resolvidos).
     *
     * @return lista de incidentes ativos ordenados por risco decrescente
     */
    @Query("SELECT i FROM IncidentEntity i LEFT JOIN FETCH i.productiveUnit WHERE i.status <> 'SOLVED' ORDER BY i.riskFactor DESC")
    List<IncidentEntity> findAllActiveOrderByRisk();

    /**
     * Conta incidentes por status.
     *
     * @param status status do incidente
     * @return quantidade de incidentes
     */
    long countByStatus(IncidentStatus status);

    /**
     * Conta incidentes dentro de uma lista de status.
     * @param status status do incidente
     *
     * @return quantidade de incidents
     */
    long countByStatusIn(List<IncidentStatus> status);

    /**
     * Busca incidentes dentro de um raio sem filtro de status.
     *
     * @param longitude    longitude do ponto central
     * @param latitude     latitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @return lista de incidentes dentro do raio
     */
    @Query(value = """
        SELECT * FROM incidents
        WHERE ST_DWithin(
            location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
            :radiusMeters
        )
        ORDER BY risk_factor DESC
        """, nativeQuery = true)
    List<IncidentEntity> findWithinRadius(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters
    );

    /**
     * Busca incidentes dentro de um raio filtrando por status.
     *
     * @param longitude    longitude do ponto central
     * @param latitude     latitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @param status       lista de status aceitos
     * @return lista de incidentes dentro do raio com status compatível
     */
    @Query(value = """
        SELECT * FROM incidents
        WHERE ST_DWithin(
            location::geography,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
            :radiusMeters
        )
        AND status IN (:status)
        ORDER BY risk_factor DESC
        """, nativeQuery = true)
    List<IncidentEntity> findWithinRadiusByStatus(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("status") List<String> status
    );

}
