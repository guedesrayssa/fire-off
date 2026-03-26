package com.suzano.backend.productiveunit.repository;

import com.suzano.backend.productiveunit.entity.ProductiveUnitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repositorio JPA para {@link ProductiveUnitEntity}.
 */
@Repository
public interface ProductiveUnitRepository extends JpaRepository<ProductiveUnitEntity, UUID> {

    /**
     * Verifica se existe unidade com o codigo informado.
     *
     * @param code codigo da unidade
     * @return true se existir
     */
    boolean existsByCode(String code);
}
