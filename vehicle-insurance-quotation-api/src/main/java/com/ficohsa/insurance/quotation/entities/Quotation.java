package com.ficohsa.insurance.quotation.entities;

import com.ficohsa.insurance.quotation.models.enums.QuotationStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "quotations")
@Data
public class Quotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "El código de referencia de la cotización es obligatorio")
    @Size(max = 32, message = "El código de referencia no puede superar los 32 caracteres")
    @Column(name = "reference_code", nullable = false, length = 32, unique = true)
    private String referenceCode;

    @NotNull(message = "El usuario asociado a la cotización es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    @NotNull(message = "El producto asociado a la cotización es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Product product;

    @NotNull(message = "El año del vehículo es obligatorio")
    @Min(value = 1900, message = "El año del vehículo no puede ser menor a 1900")
    @Max(value = 2100, message = "El año del vehículo no es válido")
    @Column(name = "vehicle_year", nullable = false)
    private Integer vehicleYear;

    @NotBlank(message = "La marca del vehículo es obligatoria")
    @Size(max = 60, message = "La marca del vehículo no puede superar los 60 caracteres")
    @Column(name = "vehicle_brand", nullable = false, length = 60)
    private String vehicleBrand;

    @NotBlank(message = "El modelo del vehículo es obligatorio")
    @Size(max = 80, message = "El modelo del vehículo no puede superar los 80 caracteres")
    @Column(name = "vehicle_model", nullable = false, length = 80)
    private String vehicleModel;

    @NotNull(message = "El valor del vehículo es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor del vehículo debe ser mayor que cero")
    @Digits(integer = 13, fraction = 2, message = "El valor del vehículo debe contener como máximo 13 enteros y 2 decimales")
    @Column(name = "vehicle_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal vehicleValue;

    @NotNull(message = "El precio cotizado es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio cotizado no puede ser negativo")
    @Digits(integer = 13, fraction = 2, message = "El precio cotizado debe contener como máximo 13 enteros y 2 decimales")
    @Column(name = "quoted_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal quotedPrice;

    @NotNull(message = "El estado de la cotización es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private QuotationStatus status = QuotationStatus.CREATED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
