package com.suzano.backend.config.repository;

import com.suzano.backend.config.entity.AlgorithmConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AlgorithmConfigurationRepository extends JpaRepository<AlgorithmConfigurationEntity, Integer> {
}
