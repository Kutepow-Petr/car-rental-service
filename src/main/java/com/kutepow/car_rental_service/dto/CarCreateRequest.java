package com.kutepow.car_rental_service.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CarCreateRequest(
    @NotNull Integer manufacturerId,
    @NotNull Integer categoryId,
    @NotBlank String model,
    @NotNull @Min(1900) Integer year,
    @NotBlank
    @Pattern(regexp = "^[АВЕКМНОРСТУХ]{1}\\d{3}[АВЕКМНОРСТУХ]{2}\\d{2,3}$")
    String licensePlate,
    @NotNull @Positive BigDecimal dailyRate,
    @NotNull @PositiveOrZero BigDecimal depositAmount
) {}