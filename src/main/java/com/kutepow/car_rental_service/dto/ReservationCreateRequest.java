package com.kutepow.car_rental_service.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationCreateRequest(
    @NotNull Integer userId,
    @NotNull Integer carId,
    @NotNull @Future LocalDateTime startDate,
    @NotNull @Future LocalDateTime endDate,
    @NotNull BigDecimal totalPrice
    ) {}
