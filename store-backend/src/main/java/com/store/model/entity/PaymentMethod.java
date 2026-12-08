package com.store.model.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "app_payment_method")
@Setter 
@Getter 
public class PaymentMethod {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_method_id")
    private Long paymentMethodId;

    @ManyToOne 
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User cannot be null")
    private User user;

    @Column(name = "stripe_payment_method_id", unique = true, nullable = false)
    @Size(max = 255, message =  "stripePaymentMethodId must be 255 or less")
    @NotNull(message = "stripePaymentMethodId cannot be null")
    private String stripePaymentMethodId;

    @Size(max = 20, message = "Brand must be 20 characters or less")
    @Column(length = 20)
    private String brand;

    @Column(name = "last_four", length = 4)
    @Size(max = 4, message = "LastFour must be 4 characters or less")
    private String lastFour;

    @Column(name = "exp_month")
    private Integer expMonth;

    @Column(name = "exp_year")
    private Integer expYear;

    @Column(name = "is_default", nullable = false)
    private Boolean isDefault = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;
    
}