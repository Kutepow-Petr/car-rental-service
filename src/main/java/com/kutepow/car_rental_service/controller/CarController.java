package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.dto.CarCreateRequest;
import com.kutepow.car_rental_service.dto.CarResponse;
import com.kutepow.car_rental_service.dto.CarSearchProjection;
import com.kutepow.car_rental_service.service.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {

  private final CarService carService;

  @GetMapping("/search")
  public ResponseEntity<List<CarSearchProjection>> searchAvailableCars(
      @RequestParam(required = false) String category,
      @RequestParam(required = false) String manufacturer,
      @RequestParam(required = false) String country,
      @RequestParam(required = false) String model,
      @RequestParam(required = false) BigDecimal maxRate
  ) {
    return ResponseEntity.ok(
        carService.searchAvailableCars(category, manufacturer, country, model, maxRate)
    );
  }

  @GetMapping
  public ResponseEntity<List<CarResponse>> getAllCars() {
    return ResponseEntity.ok(carService.getAllCars());
  }

  @GetMapping("/{id}")
  public ResponseEntity<CarResponse> getCarById(@PathVariable Integer id) {
    return ResponseEntity.ok(carService.getCarById(id));
  }

  @PostMapping
  public ResponseEntity<CarResponse> createCar(@Valid @RequestBody CarCreateRequest request) {
    CarResponse created = carService.createCar(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCar(@PathVariable Integer id) {
    carService.deleteCar(id);
    return ResponseEntity.noContent().build();
  }
}
