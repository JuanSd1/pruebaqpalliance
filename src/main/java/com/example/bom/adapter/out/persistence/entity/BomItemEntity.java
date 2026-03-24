package com.example.bom.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("BOM_ITEMS")
public record BomItemEntity(
        @Id Long id,
        @Column("PRODUCT_ID") Long productId,
        @Column("MATERIAL") String material,
        @Column("QUANTITY_PER_UNIT") Integer quantityPerUnit
) {
}
