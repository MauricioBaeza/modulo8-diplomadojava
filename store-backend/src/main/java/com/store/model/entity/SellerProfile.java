package com.store.model.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "app_seller_profile")
@Getter
@Setter
public class SellerProfile {
    
    @Id 
    @JoinColumn(name = "user_id")
    private Long userId;

    @OneToOne 
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "store_name", nullable = false)
    @Size(max = 50, message = "storeName must be 50 characters or less")
    private String storeName;

    @Column(name = "tax_id")
    @Size(max = 20, message = "taxId must be 20 characters or less")
    private String taxId;

    @NotNull(message = "verfied cannot be null")
    @Column(nullable = false)
    private Boolean verified = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

}