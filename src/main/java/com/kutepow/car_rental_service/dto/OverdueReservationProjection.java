package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface OverdueReservationProjection {
  Integer getId();
  Integer getUserId();
  Integer getCarId();
  LocalDateTime getStartDate();
  LocalDateTime getEndDate();
  String getOverdue();
  BigDecimal getTotalPrice();
  String getStatus();
  LocalDateTime getCreatedAt();
}