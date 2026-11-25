package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.UserLoginRequest;
import com.kutepow.car_rental_service.dto.UserRegisterRequest;
import com.kutepow.car_rental_service.dto.UserResponse;
import com.kutepow.car_rental_service.dto.UserUpdateRequest;
import com.kutepow.car_rental_service.entity.User;

import java.util.List;

public interface UserService {

  UserResponse register(UserRegisterRequest request);
  UserResponse login(UserLoginRequest request);
  UserResponse updateUser(Integer id, UserUpdateRequest request);
  List<UserResponse> getAllUsers();
  UserResponse getUserById(Integer id);
  void deleteUser(Integer id);

  User getUserEntityById(Integer id);
}
