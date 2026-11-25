package com.kutepow.car_rental_service.mapper;

import com.kutepow.car_rental_service.dto.UserRegisterRequest;
import com.kutepow.car_rental_service.dto.UserResponse;
import com.kutepow.car_rental_service.entity.User;
import com.kutepow.car_rental_service.entity.UserRole;
import com.kutepow.car_rental_service.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResponse toResponse(User user) {
    return new UserResponse(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmail(),
        user.getPhone(),
        user.getDriverLicense(),
        user.getRole().name()
    );
  }

  public User toEntity(UserRegisterRequest request, String hashedPassword) {
    User user = new User();
    user.setFirstName(request.firstName());
    user.setLastName(request.lastName());
    user.setEmail(request.email());
    user.setPhone(request.phone());
    user.setDriverLicense(request.driverLicense());
    user.setPasswordHash(hashedPassword);
    user.setRole(UserRole.client);
    return user;
  }
}
