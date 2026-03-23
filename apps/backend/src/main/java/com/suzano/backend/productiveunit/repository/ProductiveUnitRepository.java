package com.suzano.backend.productiveunit.repository;

import com.suzano.backend.productiveunit.entity.ProductiveUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProductiveUnitRepository extends JpaRepository<ProductiveUnitEntity, UUID> {
    boolean existsByCode(String code);
}
