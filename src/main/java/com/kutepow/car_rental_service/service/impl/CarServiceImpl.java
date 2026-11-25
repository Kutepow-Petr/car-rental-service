package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.dto.CarCreateRequest;
import com.kutepow.car_rental_service.dto.CarResponse;
import com.kutepow.car_rental_service.dto.CarSearchProjection;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;
import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.entity.Manufacturer;
import com.kutepow.car_rental_service.mapper.CarMapper;
import com.kutepow.car_rental_service.repository.CarRepository;
import com.kutepow.car_rental_service.service.CarService;
import com.kutepow.car_rental_service.service.CategoryService;
import com.kutepow.car_rental_service.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CarServiceImpl implements CarService {

  private final CarRepository carRepository;
  private final CarMapper carMapper;
  private final ManufacturerService manufacturerService;
  private final CategoryService categoryService;

  @Override
  public List<CarSearchProjection> searchAvailableCars(
      String category,
      String manufacturer,
      String country,
      String model,
      BigDecimal maxRate
  ) {
    return carRepository.searchCars(category, manufacturer, country, model, maxRate);
  }

  @Override
  public List<CarResponse> getAllCars() {
    return carRepository.findAll()
        .stream()
        .map(carMapper::toResponse)
        .toList();
  }

  @Override
  public CarResponse getCarById(Integer id) {
    Car car = getCarEntityById(id);
    return carMapper.toResponse(car);
  }

  @Override
  @Transactional
  public CarResponse createCar(CarCreateRequest request) {
    if (carRepository.existsByLicensePlate(request.licensePlate())) {
      throw new IllegalArgumentException("Автомобиль с госномером " + request.licensePlate() + " уже существует");
    }

    Manufacturer manufacturer = manufacturerService.getManufacturerById(request.manufacturerId());
    Category category = categoryService.getCategoryById(request.categoryId());

    Car car = carMapper.toEntity(request, manufacturer, category);
    Car savedCar = carRepository.save(car);

    return carMapper.toResponse(savedCar);
  }

  @Override
  @Transactional
  public void deleteCar(Integer id) {
    if (!carRepository.existsById(id)) {
      throw new EntityNotFoundException("Автомобиль с ID " + id + " не найден");
    }
    carRepository.deleteById(id);
  }

  @Override
  public Car getCarEntityById(Integer id) {
    return carRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Автомобиль с ID " + id + " не найден"));
  }

  @Override
  @Transactional
  public Car updateCarStatus(Integer id, CarStatus newStatus) {
    Car car = getCarEntityById(id);
    car.setStatus(newStatus);
    return carRepository.save(car);
  }
}
