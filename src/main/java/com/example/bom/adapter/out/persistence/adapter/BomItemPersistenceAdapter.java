package com.example.bom.adapter.out.persistence.adapter;

import com.example.bom.adapter.out.persistence.mapper.PersistenceMapper;
import com.example.bom.adapter.out.persistence.repository.BomItemR2dbcRepository;
import com.example.bom.domain.model.BomItem;
import com.example.bom.domain.port.out.BomItemRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class BomItemPersistenceAdapter implements BomItemRepositoryPort {

    private final BomItemR2dbcRepository repository;

    public BomItemPersistenceAdapter(BomItemR2dbcRepository repository) {
        this.repository = repository;
    }

    @Override
    public Mono<BomItem> save(BomItem bomItem) {
        return repository.save(PersistenceMapper.toEntity(bomItem))
                .map(PersistenceMapper::toDomain)
                .doOnSuccess(saved -> log.info("Bom item saved in database. id={}, productId={}, material={}",
                        saved.id(), saved.productId(), saved.material()))
                .doOnError(error -> log.error("Error saving bom item. productId={}, material={}",
                        bomItem.productId(), bomItem.material(), error));
    }

    @Override
    public Flux<BomItem> findByProductId(Long productId) {
        return repository.findByProductId(productId)
                .map(PersistenceMapper::toDomain)
                .doOnSubscribe(subscription -> log.debug("Searching bom items by productId={}", productId))
                .doOnError(error -> log.error("Error finding bom items by productId={}", productId, error));
    }

    @Override
    public Mono<Boolean> existsMaterial(Long productId, String material) {
        return repository.existsMaterial(productId, material)
                .doOnSuccess(exists -> log.debug("Material existence checked. productId={}, material={}, exists={}",
                        productId, material, exists))
                .doOnError(error -> log.error("Error checking material existence. productId={}, material={}",
                        productId, material, error));
    }
}