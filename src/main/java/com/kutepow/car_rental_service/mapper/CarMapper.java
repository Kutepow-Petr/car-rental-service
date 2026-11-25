package com.kutepow.car_rental_service.mapper;

import com.kutepow.car_rental_service.dto.CarCreateRequest;
import com.kutepow.car_rental_service.dto.CarResponse;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;
import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.entity.Manufacturer;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CarMapper {

  public CarResponse toResponse(Car car) {
    return new CarResponse(
        car.getId(),
        car.getManufacturer().getName(),
        car.getManufacturer().getCountry(),
        car.getCategory().getName(),
        car.getModel(),
        car.getYear(),
        car.getLicensePlate(),
        car.getDailyRate(),
        car.getDepositAmount(),
        car.getStatus().name()
    );
  }

  public Car toEntity(CarCreateRequest request, Manufacturer manufacturer, Category category) {
    Car car = new Car();
    car.setManufacturer(manufacturer);
    car.setCategory(category);
    car.setModel(request.model());
    car.setYear(request.year());
    car.setLicensePlate(request.licensePlate());
    car.setDailyRate(request.dailyRate());
    car.setDepositAmount(request.depositAmount());
    car.setStatus(CarStatus.available);
    return car;
  }
}
