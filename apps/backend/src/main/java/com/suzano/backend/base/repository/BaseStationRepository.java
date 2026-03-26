package com.suzano.backend.base.repository;

import com.suzano.backend.base.entity.BaseStationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio JPA para {@link BaseStationEntity}.
 */
@Repository
public interface BaseStationRepository extends JpaRepository<BaseStationEntity, UUID> {
}
