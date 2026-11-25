package com.kutepow.car_rental_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserLoginRequest(
    @NotBlank @Email(message = "Некорректный формат email") String email,
    @NotBlank @Size(min = 6, message = "Неверный пароль") String password
) {}