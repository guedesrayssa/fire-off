package com.suzano.backend.incident.repository;

import com.suzano.backend.incident.entity.ReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.Instant;
import java.util.UUID;

/**
 * Repositorio JPA para acesso a tabela de reportes.
 *
 * @see ReportEntity
 */
@Repository
public interface ReportRepository extends JpaRepository<ReportEntity, UUID> {

    /**
     * Busca todos os reportes de um incidente.
     *
     * @param incidentId UUID do incidente
     * @return lista de reportes
     */
    List<ReportEntity> findByIncidentId(UUID incidentId);

    /**
     * Conta reportes criados a partir de um instante.
     *
     * @param createdAt instante inicial considerado
     * @return quantidade de reportes criados desde o instante informado
     */
    long countByCreatedAtGreaterThanEqual(Instant createdAt);

    /**
     * Conta reportes por fonte de origem.
     * 
     * @return lista com source e contagem de reportes.
     */
    @org.springframework.data.jpa.repository.Query("SELECT r.source, count(r) FROM ReportEntity r GROUP BY r.source")
    List<Object[]> countReportsBySource();
}
