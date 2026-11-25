package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {

  boolean existsByNameIgnoreCase(String name);
  List<Category> findByNameContainingIgnoreCase(String name);
}
