package com.suzano.backend.baseStation.repository;

import com.suzano.backend.baseStation.entity.BaseStationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BaseStationRepository extends JpaRepository<BaseStationEntity, UUID> {
}
