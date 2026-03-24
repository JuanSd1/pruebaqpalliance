package com.example.bom.adapter.out.persistence.repository;

import com.example.bom.adapter.out.persistence.entity.BomItemEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface BomItemR2dbcRepository extends ReactiveCrudRepository<BomItemEntity, Long> {

    Flux<BomItemEntity> findByProductId(Long productId);

    @Query("""
       SELECT CASE WHEN COUNT(*) > 0 THEN TRUE ELSE FALSE END
       FROM BOM_ITEMS
       WHERE PRODUCT_ID = :productId
         AND UPPER(MATERIAL) = UPPER(:material)
       """)
    Mono<Boolean> existsMaterial(
            @Param("productId") Long productId,
            @Param("material") String material
    );
}
