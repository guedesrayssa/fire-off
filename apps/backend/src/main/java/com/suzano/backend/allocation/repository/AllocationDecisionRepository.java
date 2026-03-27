package com.suzano.backend.allocation.repository;

import com.suzano.backend.allocation.entity.AllocationDecisionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AllocationDecisionRepository extends JpaRepository<AllocationDecisionEntity, UUID> {

    List<AllocationDecisionEntity> findByIncidentId(UUID incidentId);
    long countByIncidentId(UUID incidentId);
    List<AllocationDecisionEntity> findBySuggestionId(UUID suggestionId);
    List<AllocationDecisionEntity> findByResourceId(UUID resourceId);

}
