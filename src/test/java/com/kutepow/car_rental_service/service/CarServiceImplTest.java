package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.CarCreateRequest;
import com.kutepow.car_rental_service.dto.CarResponse;
import com.kutepow.car_rental_service.dto.CarSearchProjection;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;
import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.entity.Manufacturer;
import com.kutepow.car_rental_service.mapper.CarMapper;
import com.kutepow.car_rental_service.repository.CarRepository;
import com.kutepow.car_rental_service.service.impl.CarServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

  @Mock
  private CarRepository carRepository;

  @Mock
  private CarMapper carMapper;

  @Mock
  private ManufacturerService manufacturerService;

  @Mock
  private CategoryService categoryService;

  @InjectMocks
  private CarServiceImpl carService;

  private Car car;
  private Manufacturer manufacturer;
  private Category category;
  private CarCreateRequest request;
  private CarResponse response;

  @BeforeEach
  void setUp() {
    manufacturer = new Manufacturer();
    manufacturer.setId(1);
    manufacturer.setName("Toyota");
    manufacturer.setCountry("Japan");

    category = new Category();
    category.setId(2);
    category.setName("Sedan");

    car = new Car();
    car.setId(10);
    car.setManufacturer(manufacturer);
    car.setCategory(category);
    car.setModel("Camry");
    car.setYear(2024);
    car.setLicensePlate("А123ВС77");
    car.setDailyRate(new BigDecimal("50.00"));
    car.setDepositAmount(new BigDecimal("100.00"));
    car.setStatus(CarStatus.available);

    request = new CarCreateRequest(
        1,
        2,
        "Camry",
        2024,
        "А123ВС77",
        new BigDecimal("50.00"),
        new BigDecimal("100.00")
    );

    response = new CarResponse(
        10,
        "Toyota",
        "Japan",
        "Sedan",
        "Camry",
        2024,
        "А123ВС77",
        new BigDecimal("50.00"),
        new BigDecimal("100.00"),
        "available"
    );
  }

  @Test
  void searchAvailableCars_ShouldDelegateToRepository() {
    List<CarSearchProjection> expected = List.of(org.mockito.Mockito.mock(CarSearchProjection.class));
    BigDecimal maxRate = new BigDecimal("80.00");
    when(carRepository.searchCars("Sedan", "Toyota", "Japan", "Camry", maxRate))
        .thenReturn(expected);

    List<CarSearchProjection> actual = carService.searchAvailableCars(
        "Sedan", "Toyota", "Japan", "Camry", maxRate
    );

    assertSame(expected, actual);
    verify(carRepository).searchCars("Sedan", "Toyota", "Japan", "Camry", maxRate);
  }

  @Test
  void getAllCars_ShouldMapAllEntities() {
    when(carRepository.findAll()).thenReturn(List.of(car));
    when(carMapper.toResponse(car)).thenReturn(response);

    List<CarResponse> actual = carService.getAllCars();

    assertEquals(List.of(response), actual);
    verify(carRepository).findAll();
    verify(carMapper).toResponse(car);
  }

  @Test
  void getCarById_WhenCarExists_ShouldReturnResponse() {
    when(carRepository.findById(10)).thenReturn(Optional.of(car));
    when(carMapper.toResponse(car)).thenReturn(response);

    CarResponse actual = carService.getCarById(10);

    assertSame(response, actual);
    verify(carRepository).findById(10);
    verify(carMapper).toResponse(car);
  }

  @Test
  void getCarById_WhenCarDoesNotExist_ShouldThrow() {
    when(carRepository.findById(999)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> carService.getCarById(999));
    verify(carRepository).findById(999);
    verifyNoInteractions(carMapper);
  }

  @Test
  void createCar_WhenLicensePlateIsFree_ShouldSaveMappedCar() {
    when(carRepository.existsByLicensePlate(request.licensePlate())).thenReturn(false);
    when(manufacturerService.getManufacturerById(1)).thenReturn(manufacturer);
    when(categoryService.getCategoryById(2)).thenReturn(category);
    when(carMapper.toEntity(request, manufacturer, category)).thenReturn(car);
    when(carRepository.save(car)).thenReturn(car);
    when(carMapper.toResponse(car)).thenReturn(response);

    CarResponse actual = carService.createCar(request);

    assertSame(response, actual);
    verify(manufacturerService).getManufacturerById(1);
    verify(categoryService).getCategoryById(2);
    verify(carMapper).toEntity(request, manufacturer, category);
    verify(carRepository).save(car);
    verify(carMapper).toResponse(car);
  }

  @Test
  void createCar_WhenLicensePlateAlreadyExists_ShouldThrow() {
    when(carRepository.existsByLicensePlate(request.licensePlate())).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> carService.createCar(request));

    verify(carRepository, never()).save(any(Car.class));
    verifyNoInteractions(manufacturerService, categoryService, carMapper);
  }

  @Test
  void deleteCar_WhenCarExists_ShouldDeleteById() {
    when(carRepository.existsById(10)).thenReturn(true);

    carService.deleteCar(10);

    verify(carRepository).existsById(10);
    verify(carRepository).deleteById(10);
  }

  @Test
  void deleteCar_WhenCarDoesNotExist_ShouldThrow() {
    when(carRepository.existsById(999)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> carService.deleteCar(999));
    verify(carRepository, never()).deleteById(999);
  }

  @Test
  void updateCarStatus_ShouldUpdateAndSaveCar() {
    when(carRepository.findById(10)).thenReturn(Optional.of(car));
    when(carRepository.save(car)).thenReturn(car);

    Car actual = carService.updateCarStatus(10, CarStatus.rented);

    assertSame(car, actual);
    assertEquals(CarStatus.rented, car.getStatus());
    verify(carRepository).save(car);
  }
}
