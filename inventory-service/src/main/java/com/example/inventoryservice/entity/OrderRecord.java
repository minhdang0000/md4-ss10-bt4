package com.example.inventoryservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderRecord {

    @Id
    private String id;

    @Column(name = "medicine_id")
    private Long medicineId;

    private Integer quantity;

    @Column(name = "price_sell")
    private BigDecimal priceSell;

    @Column(name = "total_amount")
    private BigDecimal totalAmount;

    private Instant timestamp;
}
