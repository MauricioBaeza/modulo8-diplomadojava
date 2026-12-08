package com.store.model.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "app_address")
@Getter 
@Setter
@AllArgsConstructor 
@NoArgsConstructor 
public class Address {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id", nullable = false)
    private Long addressId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Size(max = 30, message = "Alias must be 30 characters or less")
    @Column(length = 30)
    private String alias;

    @NotNull(message = "recipientName cannot be null")
    @Column(name = "recipient_name", nullable = false, length = 100)
    @Size(max = 100, message = "RecipientName must be 100 characters or less")
    private String recipientName;

    @NotNull(message = "phone cannot be null")
    @Size(max = 20, message = "Phone must be 20 characters or less")
    @Column(length = 20, nullable = false)
    private String phone;

    @NotNull(message = "street cannot be null")
    @Size(max = 150, message = "Street must be 150 characters or less")
    @Column(nullable = false, length = 150)
    private String street;

    @Column(name = "ext_number", length = 10)
    @Size(max = 10, message = "ExtNumber must be 10 characters or less")
    private String extNumber;

    @Column(name = "int_number", length = 10)
    @Size(max = 10, message = "IntNumber must be 10 characters or less")
    private String intNumber;

    @Size(max = 100, message = "Neighborhood must be 100 chracters or less")
    @Column(length = 100)
    private String neighborhood;

    @NotNull(message = "city cannot be null")
    @Size(max = 100, message = "City must be 100 characters or less")
    @Column(nullable = false, length = 100)
    private String city;

    @NotNull(message = "state cannot be null")
    @Size(max = 100, message = "State must be 100 characters or less")
    @Column(nullable = false, length = 100)
    private String state;

    @NotNull(message = "zipCode cannot be null")
    @Size(max = 10, message = "ZipCode must be 10 characters or less")
    @Column(name = "zip_code", nullable = false, length = 10)
    private String zipCode;

    @NotNull(message = "Country cannot be null")
    @Size(max = 60, message = "Country must be 60 characters or less")
    @Column(nullable = false, length = 60)
    private String country = "Mexico";

    @Column(name = "is_default", nullable = false)
    private boolean isDefault = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp 
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

}