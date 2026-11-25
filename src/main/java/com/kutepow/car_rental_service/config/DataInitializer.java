package com.kutepow.car_rental_service.config;

import com.kutepow.car_rental_service.dto.*;
import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.repository.*;
import com.kutepow.car_rental_service.service.*;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.kutepow.car_rental_service.entity.Manufacturer;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

  private final ObjectMapper objectMapper;
  private final ManufacturerService manufacturerService;
  private final ManufacturerRepository manufacturerRepository;
  private final CategoryRepository categoryRepository;
  private final CategoryService categoryService;
  private final CarRepository carRepository;
  private final CarService carService;
  private final UserRepository userRepository;
  private final UserService userService;
  private final ReservationRepository reservationRepository;
  private final ReservationService reservationService;
  private final PaymentRepository paymentRepository;
  private final PaymentService paymentService;

  @Bean
  public CommandLineRunner initDatabase() {
    return args -> {
      if (manufacturerRepository.count() == 0) {
        InputStream inputStream = new ClassPathResource("seed/manufacturers.json").getInputStream();
        List<Manufacturer> manufacturers = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (Manufacturer manufacturer : manufacturers) {
          try {
            manufacturerService.createManufacturer(manufacturer);
          } catch (Exception e) {
            log.warn("Не удалось добавить производителя {}: {}",
                manufacturer.getName(), e.getMessage());
          }
        }
      }

      if (categoryRepository.count() == 0) {
        InputStream inputStream = new ClassPathResource("seed/categories.json").getInputStream();
        List<Category> categories = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (Category category : categories) {
          try {
            categoryService.createCategory(category);
          } catch (Exception e) {
            log.warn("Не удалось добавить категорию автомобилей {}: {}",
                category.getName(), e.getMessage());
          }
        }
      }

      if (carRepository.count() == 0) {
        InputStream inputStream = new ClassPathResource("seed/cars.json").getInputStream();
        List<CarCreateRequest> cars = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (CarCreateRequest car : cars) {
          try {
            carService.createCar(car);
          } catch (Exception e) {
            log.warn("Не удалось добавить автомобиль {}: {}",
                car.model(), e.getMessage());
          }
        }
      }

      if (userRepository.count() == 1) {
        InputStream inputStream = new ClassPathResource("seed/users.json").getInputStream();
        List<UserRegisterRequest> users = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (UserRegisterRequest user : users) {
          try {
            userService.register(user);
          } catch (Exception e) {
            log.warn("Не удалось зарегистрировать пользователя {} {}: {}",
                user.firstName(), user.lastName(), e.getMessage());
          }
        }
      }

      if (reservationRepository.count() == 0) {
        InputStream inputStream = new ClassPathResource("seed/reservations.json").getInputStream();
        List<ReservationCreateRequest> reservations = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (ReservationCreateRequest reservation : reservations) {
          try {
            reservationService.createReservation(reservation);
          } catch (Exception e) {
            log.warn("Не удалось добавить бронирование для пользователя с ID={} и машиной с ID={}: {}",
                reservation.userId(), reservation.carId(), e.getMessage());
          }
        }
      }

      if (paymentRepository.count() == 0) {
        InputStream inputStream = new ClassPathResource("seed/payments.json").getInputStream();
        List<PaymentCreateRequest> payments = objectMapper.readValue(inputStream, new TypeReference<>() {});
        for (PaymentCreateRequest payment : payments) {
          try {
            paymentService.processPayment(payment);
          } catch (Exception e) {
            log.warn("Не удалось обработать платёж для брони ID={}: {}",
                payment.reservationId(), e.getMessage());
          }
        }
      }
    };
  }
}