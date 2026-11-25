package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.dto.CarSearchProjection;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Integer> {

  @Query(value = """
            SELECT * FROM fn_search_cars(
                CAST(:category AS VARCHAR),
                CAST(:manufacturer AS VARCHAR),
                CAST(:country AS VARCHAR),
                CAST(:model AS VARCHAR),
                CAST(:maxRate AS NUMERIC)
            )
            """, nativeQuery = true)
  List<CarSearchProjection> searchCars(
      @Param("category") String category,
      @Param("manufacturer") String manufacturer,
      @Param("country") String country,
      @Param("model") String model,
      @Param("maxRate") BigDecimal maxRate
  );

  boolean existsByLicensePlate(String licensePlate);
  List<Car> findByManufacturerId(Integer manufacturerId);
  List<Car> findByCategoryId(Integer categoryId);
  List<Car> findByModelContainingIgnoreCase(String model);
  List<Car> findByYear(Integer year);
  Optional<Car> findByLicensePlate(String licensePlate);
  List<Car> findByDailyRate(BigDecimal dailyRate);
  List<Car> findByDepositAmount(BigDecimal depositAmount);
  List<Car> findByStatus(CarStatus status);
}