package com.suzano.backend.base.service;

import com.suzano.backend.base.dto.BaseStationResponseDTO;
import com.suzano.backend.base.dto.CreateBaseStationRequestDTO;
import com.suzano.backend.base.entity.BaseStationEntity;
import com.suzano.backend.base.repository.BaseStationRepository;
import com.suzano.backend.shared.exception.NotFoundException;
import com.suzano.backend.shared.geo.GeoPointConverter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Servico de dominio para operacoes com bases de operacao.
 *
 * <p>Contem regras de negocio e orquestra persistencia de bases.</p>
 */
@Service
public class BaseStationService {

    private final BaseStationRepository repository;

    public BaseStationService(BaseStationRepository repository) {
        this.repository = repository;
    }

    /**
     * Retorna todas as bases cadastradas.
     *
     * @return lista de DTOs (nunca null, pode ser vazia)
     */
    public List<BaseStationResponseDTO> findAll() {
        return repository.findAll().stream()
                .map(BaseStationResponseDTO::from)
                .toList();
    }

    /**
     * Busca base por identificador.
     *
     * @param id UUID da base
     * @return DTO com dados da base
     * @throws NotFoundException se nao encontrada
     */
    public BaseStationResponseDTO findById(UUID id) {
        BaseStationEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Base de operacao", id));
        return BaseStationResponseDTO.from(entity);
    }

    /**
     * Cria nova base de operacao.
     *
     * @param request dados validados da requisicao
     * @return DTO da base criada
     */
    @Transactional
    public BaseStationResponseDTO create(CreateBaseStationRequestDTO request) {
        BaseStationEntity entity = new BaseStationEntity(
                UUID.randomUUID(),
                request.name(),
                GeoPointConverter.createPoint(request.latitude(), request.longitude()),
                Instant.now()
        );

        BaseStationEntity saved = repository.save(entity);
        return BaseStationResponseDTO.from(saved);
    }

    /**
     * Remove uma base de operacao.
     *
     * @param id UUID da base a ser removida
     * @throws NotFoundException se nao encontrada
     */
    @Transactional
    public void delete(UUID id) {
        BaseStationEntity entity = repository.findById(id)
                .orElseThrow(() -> NotFoundException.forEntity("Base de operacao", id));
        repository.delete(entity);
    }
}
