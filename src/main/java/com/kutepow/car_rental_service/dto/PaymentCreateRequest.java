package com.kutepow.car_rental_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentCreateRequest(
    @NotNull Integer reservationId,
    @NotNull @Positive BigDecimal amount,
    @NotBlank String paymentMethod
) {}
