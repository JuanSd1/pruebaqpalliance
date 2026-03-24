package com.example.bom.adapter.out.persistence.mapper;

import com.example.bom.adapter.out.persistence.entity.BomItemEntity;
import com.example.bom.adapter.out.persistence.entity.ProductEntity;
import com.example.bom.domain.model.BomItem;
import com.example.bom.domain.model.Product;

public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static ProductEntity toEntity(Product product) {
        return new ProductEntity(product.id(), product.name());
    }

    public static Product toDomain(ProductEntity entity) {
        return new Product(entity.id(), entity.name());
    }

    public static BomItemEntity toEntity(BomItem bomItem) {
        return new BomItemEntity(
                bomItem.id(),
                bomItem.productId(),
                bomItem.material(),
                bomItem.quantityPerUnit()
        );
    }

    public static BomItem toDomain(BomItemEntity entity) {
        return new BomItem(
                entity.id(),
                entity.productId(),
                entity.material(),
                entity.quantityPerUnit()
        );
    }
}
