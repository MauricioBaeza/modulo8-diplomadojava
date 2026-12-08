package com.store.model.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "app_category")
@Getter 
@Setter 
public class Category {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @NotNull(message = "Name cannot be null")
    @Size(max = 50, message = "Nombre debe de tener 50 caracteres o menos")
    private String name;

    @Size(max = 150, message = "Descripcion debe de tener 150 caracteres o menos")
    private String description;

    @Size(max = 20, message = "Codigo debe de tener 20 caracteres o menos")
    @Column(unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private boolean status = true;

    @OneToMany(mappedBy = "category")
    @JsonManagedReference
    private List<Product> products;

}