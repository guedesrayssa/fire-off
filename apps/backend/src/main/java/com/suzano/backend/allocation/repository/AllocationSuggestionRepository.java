package com.suzano.backend.allocation.repository;

import com.suzano.backend.allocation.entity.AllocationSuggestionEntity;
import com.suzano.core.enums.AlgorithmType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AllocationSuggestionRepository extends JpaRepository<AllocationSuggestionEntity, UUID> {

    List<AllocationSuggestionEntity> findByIncidentId(UUID incidentId);
    List<AllocationSuggestionEntity> findByIncidentIdAndAlgorithm(UUID incidentId, AlgorithmType algorithm);
    List<AllocationSuggestionEntity> findByIncidentIdOrderByCreatedAtDesc(UUID incidentId);
    
}
