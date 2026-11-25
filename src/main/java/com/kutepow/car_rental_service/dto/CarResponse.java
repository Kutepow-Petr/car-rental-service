package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;

public record CarResponse(
    Integer id,
    String manufacturerName,
    String country,
    String categoryName,
    String model,
    Integer year,
    String licensePlate,
    BigDecimal dailyRate,
    BigDecimal depositAmount,
    String status
) {}
