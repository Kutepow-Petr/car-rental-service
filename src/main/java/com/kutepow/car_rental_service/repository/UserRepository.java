package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.User;
import com.kutepow.car_rental_service.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

  boolean existsByEmail(String email);
  boolean existsByPhone(String phone);
  boolean existsByDriverLicense(String driverLicense);
  List<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
      String firstName, String lastName);
  List<User> findByFirstNameContainingIgnoreCase(String firstName);
  List<User> findByLastNameContainingIgnoreCase(String lastName);
  Optional<User> findByEmail(String email);
  Optional<User>findByPhone(String phone);
  Optional<User>findByDriverLicense(String driverLicense);
  List<User> findByRole(UserRole role);
}
