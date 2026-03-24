package com.example.bom.adapter.out.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("PRODUCTS")
public record ProductEntity(
        @Id Long id,
        @Column("NAME") String name
) {
}
