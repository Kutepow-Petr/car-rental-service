package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.CarCreateRequest;
import com.kutepow.car_rental_service.dto.CarResponse;
import com.kutepow.car_rental_service.dto.CarSearchProjection;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CarService {

  List<CarSearchProjection> searchAvailableCars(
      String category,
      String manufacturer,
      String country,
      String model,
      BigDecimal maxRate
  );

  List<CarResponse> getAllCars();

  CarResponse getCarById(Integer id);

  CarResponse createCar(CarCreateRequest request);

  void deleteCar(Integer id);

  Car getCarEntityById(Integer id);

  Car updateCarStatus(Integer id, CarStatus newStatus);
}