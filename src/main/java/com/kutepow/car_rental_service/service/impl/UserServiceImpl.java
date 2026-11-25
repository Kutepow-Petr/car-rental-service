package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.dto.UserLoginRequest;
import com.kutepow.car_rental_service.dto.UserRegisterRequest;
import com.kutepow.car_rental_service.dto.UserResponse;
import com.kutepow.car_rental_service.dto.UserUpdateRequest;
import com.kutepow.car_rental_service.entity.User;
import com.kutepow.car_rental_service.mapper.UserMapper;
import com.kutepow.car_rental_service.repository.UserRepository;
import com.kutepow.car_rental_service.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;

  @Override
  @Transactional
  public UserResponse register(UserRegisterRequest request) {
    if (userRepository.existsByEmail(request.email())) {
      throw new IllegalArgumentException("Пользователь с таким email уже зарегистрирован");
    }

    String hashedPassword = passwordEncoder.encode(request.password());
    User user = userMapper.toEntity(request, hashedPassword);

    User savedUser = userRepository.save(user);
    return userMapper.toResponse(savedUser);
  }

  @Override
  @Transactional
  public UserResponse login(UserLoginRequest request) {
    User user = userRepository.findByEmail(request.email())
        .orElseThrow(() -> new EntityNotFoundException("Неверный email или пароль"));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new IllegalArgumentException("Неверный email или пароль");
    }

    return userMapper.toResponse(user);
  }

  @Override
  @Transactional
  public UserResponse updateUser(Integer id, UserUpdateRequest request) {
    User user = getUserEntityById(id);

    if (request.firstName() != null && !request.firstName().isBlank()) {
      user.setFirstName(request.firstName());
    }
    if (request.lastName() != null && !request.lastName().isBlank()) {
      user.setLastName(request.lastName());
    }
    if (request.email() != null && !request.email().isBlank()) {
      user.setEmail(request.email());
    }
    if (request.phone() != null) {
      user.setPhone(request.phone());
    }
    if (request.driverLicense() != null && !request.driverLicense().isBlank()) {
      user.setDriverLicense(request.driverLicense());
    }
    if (request.password() != null && !request.password().isBlank()) {
      user.setPasswordHash(passwordEncoder.encode(request.password()));
    }

    return userMapper.toResponse(user);
  }

  @Override
  public List<UserResponse> getAllUsers() {
    return userRepository.findAll()
        .stream()
        .map(userMapper::toResponse)
        .toList();
  }

  @Override
  public UserResponse getUserById(Integer id) {
    User user = getUserEntityById(id);
    return userMapper.toResponse(user);
  }

  @Override
  @Transactional
  public void deleteUser(Integer id) {
    if (!userRepository.existsById(id)) {
      throw new EntityNotFoundException("Пользователь с ID " + id + " не найден");
    }
    userRepository.deleteById(id);
  }

  @Override
  public User getUserEntityById(Integer id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Пользователь с ID " + id + " не найден"));
  }
}
