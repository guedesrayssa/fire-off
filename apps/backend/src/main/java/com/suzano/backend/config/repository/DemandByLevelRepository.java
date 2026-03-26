package com.suzano.backend.config.repository;

import com.suzano.backend.config.entity.DemandByLevelEntity;
import com.suzano.core.enums.ResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DemandByLevelRepository extends JpaRepository<DemandByLevelEntity, UUID> {
    
    Optional<DemandByLevelEntity> findByLevelAndResourceType(Integer level, ResourceType resourceType);
    
    List<DemandByLevelEntity> findByLevel(Integer level);
    
}
