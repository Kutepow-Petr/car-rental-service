package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Integer id,
    Integer reservationId,
    BigDecimal amount,
    String paymentMethod,
    LocalDateTime paidAt
) {}
