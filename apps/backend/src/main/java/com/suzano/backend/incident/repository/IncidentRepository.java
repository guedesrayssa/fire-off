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
    @Query("SELECT i FROM IncidentEntity i WHERE i.status <> 'SOLVED' ORDER BY i.riskFactor DESC")
    List<IncidentEntity> findAllActiveOrderByRisk();

    /**
     * Conta incidentes por status.
     *
     * @param status status do incidente
     * @return quantidade de incidentes
     */
    long countByStatus(IncidentStatus status);

    /**
     * Conta incidentes por uma lista de status.
     *
     * @param statuses lista de status considerados
     * @return quantidade de incidentes com qualquer um dos status informados
     */
    long countByStatusIn(List<IncidentStatus> statuses);

    /**
     * TODO: Suportar filtrar por status de ocorrencia (OPEN, WAITING_OPERATOR, IN_PROGRESS) e ordenar por risco decrescente.
     *
     * Busca incidentes dentro de um raio a partir de um ponto.
     * Utiliza funcao ST_DWithin do PostGIS para calculo de distancia.
     *
     * @param longitude    longitude do ponto central
     * @param latitude     latitude do ponto central
     * @param radiusMeters raio de busca em metros
     * @return lista de incidentes dentro do raio
     */
    @Query(value = """
        SELECT * FROM incidents
        WHERE ST_DWithin(
            location,
            ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
            :radiusMeters
        )
        AND (:filterByStatus = FALSE OR status IN (:status))
        ORDER BY risk_factor DESC
        """, nativeQuery = true)
    List<IncidentEntity> findWithinRadius(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters,
            @Param("filterByStatus") boolean filterByStatus,
            @Param("status") List<IncidentStatus> status
    );

}
