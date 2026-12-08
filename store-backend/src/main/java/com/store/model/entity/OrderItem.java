package com.store.model.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.store.model.enums.FulFillmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "app_order_item")
@Getter
@Setter
public class OrderItem {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detail_id", nullable = false)
    private Long detailId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull(message = "order cannot be null")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @NotNull(message = "product cannot be null")
    private Product product;

    @ManyToOne
    @JoinColumn(name = "seller_id", nullable = false)
    @NotNull(message = "seller cannot be null")
    private SellerProfile seller;

    @Positive
    @NotNull(message = "Amount cannot be null")
    private Integer amount;

    @Positive
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Unit Price cannot be null")
    private BigDecimal unitPrice;

    @Column(name = "fulfillment_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Ful Fillment Status cannot be null")
    private FulFillmentStatus fulFillmentStatus;

    @Size(max = 100, message = "TrackingNumber must be 100 characters or less")
    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;

    @Size(max = 50, message = "Carrier must be 50 characters or less")
    @Column(length = 50)
    private String carrier;

    @Column(name = "shipped_at")
    private LocalDateTime shippedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

}