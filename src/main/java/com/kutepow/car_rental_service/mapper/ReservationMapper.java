package com.kutepow.car_rental_service.mapper;

import com.kutepow.car_rental_service.dto.ReservationCreateRequest;
import com.kutepow.car_rental_service.dto.ReservationResponse;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;
import com.kutepow.car_rental_service.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ReservationMapper {

  public ReservationResponse toResponse(Reservation reservation) {
    return new ReservationResponse(
        reservation.getId(),
        reservation.getCar().getId(),
        reservation.getCar().getModel(),
        reservation.getStartDate(),
        reservation.getEndDate(),
        reservation.getTotalPrice(),
        reservation.getStatus().name(),
        reservation.getCreatedAt()
    );
  }

  public Reservation toEntity(ReservationCreateRequest request, User user, Car car) {
    Reservation reservation = new Reservation();
    reservation.setUser(user);
    reservation.setCar(car);
    reservation.setStartDate(request.startDate());
    reservation.setEndDate(request.endDate());
    reservation.setStatus(ReservationStatus.pending);
    reservation.setCreatedAt(LocalDateTime.now());
    return reservation;
  }
}
