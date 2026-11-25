package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.entity.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Integer> {

  boolean existsByNameIgnoreCase(String name);
  List<Manufacturer> findByNameContainingIgnoreCase(String name);
  List<Manufacturer> findByCountryContainingIgnoreCase(String country);
  List<Manufacturer> findByNameContainingIgnoreCaseAndCountryContainingIgnoreCase(String name, String country);
}
