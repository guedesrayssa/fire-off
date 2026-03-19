package com.suzano.backend.incident.repository;

import com.suzano.backend.incident.entity.ReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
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
}
