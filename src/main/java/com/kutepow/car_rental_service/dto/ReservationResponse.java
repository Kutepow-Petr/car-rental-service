package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(
    Integer id,
    Integer carId,
    String carModel,
    LocalDateTime startDate,
    LocalDateTime endDate,
    BigDecimal totalPrice,
    String status,
    LocalDateTime createdAt
) {}
