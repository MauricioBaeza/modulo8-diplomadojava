package com.store.model.entity;

import java.io.ObjectInputFilter.Status;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
@Table(name = "app_payment_transaction")
@Getter 
@Setter 
public class PaymentTransaction {
    
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull(message = "order cannot be null")
    private Order order;

    @Size(max = 255)
    @Column(name = "stripe_payment_intent_id", nullable = false, unique = true)
    @NotNull(message = "stripePaymentIntentid cannot be null")
    private String stripePaymentIntentId;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull(message = "amount cannot be null")
    @Positive
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    @Size(max = 3, message = "Currency must be 3 characters or less")
    @NotNull(message = "currency cannot be null")
    private String currency = "MXN";

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status cannot be null")
    private Status status;

    @CreationTimestamp 
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp 
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}