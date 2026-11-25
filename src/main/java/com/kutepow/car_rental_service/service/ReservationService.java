package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.OverdueReservationProjection;
import com.kutepow.car_rental_service.dto.ReservationCreateRequest;
import com.kutepow.car_rental_service.dto.ReservationResponse;
import com.kutepow.car_rental_service.dto.UserReservationProjection;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;

import java.util.List;

public interface ReservationService {

  List<UserReservationProjection> searchUserReservation(Integer userId, String status);

  List<OverdueReservationProjection> searchOverdueReservation();

  List<ReservationResponse> getAllReservations();

  ReservationResponse getReservationById(Integer id);

  ReservationResponse createReservation(ReservationCreateRequest request);

  void deleteReservation(Integer id);

  Reservation getReservationEntityById(Integer id);

  Reservation updateReservationStatus(Integer id, ReservationStatus newStatus);

  void autoCancelExpiredReservations();
}