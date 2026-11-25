package com.kutepow.car_rental_service.dto;

import java.math.BigDecimal;

public interface CarSearchProjection {
  Integer getCarId();
  String getCategoryName();
  String getManufacturerName();
  String getCountry();
  String getModel();
  Integer getYear();
  BigDecimal getDailyRate();
  BigDecimal getDepositAmount();
}