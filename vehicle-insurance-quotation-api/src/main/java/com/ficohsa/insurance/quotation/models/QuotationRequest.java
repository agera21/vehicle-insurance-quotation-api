package com.ficohsa.insurance.quotation.models;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class QuotationRequest {

    @NotNull(message = "El producto es obligatorio")
    @Positive(message = "El identificador del producto debe ser mayor que cero")
    private Long productId;

    @NotNull(message = "El año del vehículo es obligatorio")
    @Min(value = 1900, message = "El año del vehículo no puede ser menor a 1900")
    private Integer vehicleYear;

    @NotBlank(message = "La marca del vehículo es obligatoria")
    @Size(max = 60, message = "La marca del vehículo no puede superar los 60 caracteres")
    private String vehicleBrand;

    @NotBlank(message = "El modelo del vehículo es obligatorio")
    @Size(max = 80, message = "El modelo del vehículo no puede superar los 80 caracteres")
    private String vehicleModel;

    @NotNull(message = "El valor del vehículo es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor del vehículo debe ser mayor que cero")
    @Digits(integer = 13, fraction = 2, message = "El valor del vehículo debe contener como máximo 13 enteros y 2 decimales")
    private BigDecimal vehicleValue;
}