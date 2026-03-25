package com.suzano.backend.productiveunit.service;

import com.suzano.backend.productiveunit.dto.CreateProductiveUnitRequestDTO;
import com.suzano.backend.productiveunit.dto.ProductiveUnitResponseDTO;
import com.suzano.backend.productiveunit.entity.ProductiveUnitEntity;
import com.suzano.backend.productiveunit.repository.ProductiveUnitRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servico de dominio para operacoes com unidades produtivas.
 *
 * <p>Contem regras de negocio e orquestra persistencia de unidades.</p>
 */
@Service
public class ProductiveUnitService {

    private final ProductiveUnitRepository productiveUnitRepository;

    public ProductiveUnitService(ProductiveUnitRepository productiveUnitRepository) {
        this.productiveUnitRepository = productiveUnitRepository;
    }

    /**
     * Retorna todas as unidades produtivas cadastradas.
     *
     * @return lista de DTOs (nunca null, pode ser vazia)
     */
    public List<ProductiveUnitResponseDTO> findAll() {
        return productiveUnitRepository.findAll().stream()
                .map(ProductiveUnitResponseDTO::from)
                .toList();
    }

    /**
     * Busca unidade produtiva por identificador.
     *
     * @param id UUID da unidade
     * @return DTO com dados da unidade
     * @throws NotFoundException se nao encontrada
     */
    public ProductiveUnitResponseDTO findById(UUID id) {
        ProductiveUnitEntity entity = productiveUnitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Productive unit not found with id: " + id));
        return ProductiveUnitResponseDTO.from(entity);
    }

    /**
     * Cria nova unidade produtiva.
     *
     * @param request dados validados da requisicao
     * @return DTO da unidade criada
     * @throws IllegalStateException se codigo ja existir
     */
    @Transactional
    public ProductiveUnitResponseDTO create(CreateProductiveUnitRequestDTO request) {
        if (productiveUnitRepository.existsByCode(request.code())) {
            throw new IllegalStateException("Productive unit code already exists: " + request.code());
        }

        Point location = GeoPointConverter.createPoint(request.latitude(), request.longitude());
        ProductiveUnitEntity entity = new ProductiveUnitEntity(
                request.name(),
                request.code(),
                location,
                request.areaHectares()
        );

        return ProductiveUnitResponseDTO.from(productiveUnitRepository.save(entity));
    }

    /**
     * Remove uma unidade produtiva.
     *
     * @param id UUID da unidade a ser removida
     * @throws NotFoundException se nao encontrada
     */
    @Transactional
    public void delete(UUID id) {
        ProductiveUnitEntity entity = productiveUnitRepository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Unidade produtiva", id));
        productiveUnitRepository.delete(entity);
    }
}
