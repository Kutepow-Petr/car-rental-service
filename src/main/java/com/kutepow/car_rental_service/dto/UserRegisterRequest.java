package com.kutepow.car_rental_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest (
  @NotBlank @Size(min = 1, max = 50, message = "Имя не должно быть пустым")
  String firstName,
  @NotBlank @Size(min = 1, max = 50, message = "Фамилия не должна быть пустой")
  String lastName,
  @NotBlank @Email(message = "Некорректный формат email")
  String email,
  @NotBlank @Pattern(regexp = "^(\\+7|8)\\d{10}$", message = "Телефон должен начинаться с +7 или 8 и содержать 11 цифр")
  String phone,
  @NotBlank @Size(min = 5, max = 30, message = "Некорректный номер водительского удостоверения")
  String driverLicense,
  @NotBlank @Size(min = 6, message = "Пароль должен содержать минимум 6 символов")
  String password
) {}
