package com.kutepow.car_rental_service.dto;

public record UserResponse(
    Integer id,
    String firstName,
    String lastName,
    String email,
    String phone,
    String driverLicense,
    String role
) {}