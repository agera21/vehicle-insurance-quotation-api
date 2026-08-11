package com.ficohsa.insurance.quotation.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ficohsa.insurance.quotation.models.enums.CoverageType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "El código del producto es obligatorio")
    @Size(max = 30, message = "El código del producto no puede superar los 30 caracteres")
    @Column(name = "code", nullable = false, length = 30, unique = true)
    private String code;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre del producto no puede superar los 100 caracteres")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotNull(message = "El tipo de cobertura es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "coverage_type", nullable = false, length = 20)
    private CoverageType coverageType;

    @NotBlank(message = "La descripción del producto es obligatoria")
    @Size(max = 2000, message = "La descripción del producto no puede superar los 2000 caracteres")
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "El precio mínimo es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio mínimo no puede ser negativo")
    @Digits(integer = 10, fraction = 2, message = "El precio mínimo debe contener como máximo 10 enteros y 2 decimales")
    @Column(name = "min_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal minPrice;

    @NotNull(message = "El precio máximo es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio máximo no puede ser negativo")
    @Digits(integer = 10, fraction = 2, message = "El precio máximo debe contener como máximo 10 enteros y 2 decimales")
    @Column(name = "max_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal maxPrice;

    @NotBlank(message = "Las condiciones del producto son obligatorias")
    @Size(max = 3000, message = "Las condiciones del producto no pueden superar los 3000 caracteres")
    @Column(name = "conditions", nullable = false, columnDefinition = "TEXT")
    private String conditions;

    @NotNull(message = "El estado del producto es obligatorio")
    @Column(name = "active", nullable = false)
    private Boolean active = true;

//Se utiliza internamente y no es necesario devolverlo al cliente
@JsonIgnore
@CreationTimestamp
@Column(name = "created_at", nullable = false, updatable = false)
private LocalDateTime createdAt;

//Se utiliza internamente y no es necesario devolverlo al cliente
@JsonIgnore
@UpdateTimestamp
@Column(name = "updated_at", nullable = false)
private LocalDateTime updatedAt;
}
