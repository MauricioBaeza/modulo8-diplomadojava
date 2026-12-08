package com.store.model.entity;

import java.time.LocalDateTime;
import java.util.Map;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table(name = "app_stripe_event")
@Getter
@Setter
public class StripeEvent {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "event_id", nullable = false)
    private Long eventId;

    @Column(name = "stripe_event_id", length = 255, unique = true, nullable = false)
    @NotNull(message = "stripeEventId cannot be null")
    @Size(max = 255, message = "stripeEventId must be 255 or less")
    private String stripeEventId;

    @Column(nullable = false, length = 100)
    @Size(max = 100, message = "type must bet 100 characters or less")
    @NotNull(message = "type cannot be null")
    private String type;

    @Column(nullable = false)
    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @NotNull(message = "payload cannot be null")
    private Map<String, Object> payload;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @CreationTimestamp
    @NotNull(message = "createdAt cannot be null")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}