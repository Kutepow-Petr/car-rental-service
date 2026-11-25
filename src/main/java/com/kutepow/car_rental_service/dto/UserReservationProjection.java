package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface UserReservationProjection {
  Integer getReservationId();
  Integer getCarId();
  String getModel();
  String getLicensePlate();
  LocalDateTime getStartDate();
  LocalDateTime getEndDate();
  BigDecimal getTotalPrice();
  String getStatus();
  LocalDateTime getCreatedAt();
}