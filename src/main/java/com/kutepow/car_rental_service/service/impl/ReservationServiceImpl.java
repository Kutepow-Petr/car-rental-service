package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.dto.*;
import com.kutepow.car_rental_service.entity.*;
import com.kutepow.car_rental_service.mapper.ReservationMapper;
import com.kutepow.car_rental_service.repository.ReservationRepository;
import com.kutepow.car_rental_service.service.CarService;
import com.kutepow.car_rental_service.service.ReservationService;
import com.kutepow.car_rental_service.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements ReservationService {

  private final ReservationRepository reservationRepository;
  private final ReservationMapper reservationMapper;
  private final UserService userService;
  private final CarService carService;

  @Override
  public List<UserReservationProjection> searchUserReservation(Integer userId, String status) {
    return reservationRepository.findReservationsByUserIdAndStatus(userId, status);
  }

  @Override
  public List<OverdueReservationProjection> searchOverdueReservation() {
    return reservationRepository.findOverdueReservations();
  }

  @Override
  public List<ReservationResponse> getAllReservations() {
    return reservationRepository.findAll()
        .stream()
        .map(reservationMapper::toResponse)
        .toList();
  }

  @Override
  public ReservationResponse getReservationById(Integer id) {
    Reservation reservation = getReservationEntityById(id);
    return reservationMapper.toResponse(reservation);
  }

  @Override
  @Transactional
  public ReservationResponse createReservation(ReservationCreateRequest request) {
    if (!request.endDate().isAfter(request.startDate())) {
      throw new IllegalArgumentException("Дата окончания аренды должна быть позже даты начала");
    }

    User user = userService.getUserEntityById(request.userId());
    Car car = carService.getCarEntityById(request.carId());

    if (car.getStatus() == CarStatus.maintenance) {
      throw new IllegalStateException("Автомобиль находится на техническом обслуживании");
    }
    if (reservationRepository.existsOverlappingReservation(car.getId(), request.startDate(), request.endDate())) {
      throw new IllegalStateException("Автомобиль уже забронирован на выбранные даты");
    }

    long hours = Duration.between(request.startDate(), request.endDate()).toHours();
    long days = Math.max(1, (long) Math.ceil(hours / 24.0));
    BigDecimal totalPrice = car.getDailyRate().multiply(BigDecimal.valueOf(days));

    Reservation reservation = new Reservation();
    reservation.setUser(user);
    reservation.setCar(car);
    reservation.setStartDate(request.startDate());
    reservation.setEndDate(request.endDate());
    reservation.setTotalPrice(totalPrice);
    reservation.setStatus(ReservationStatus.pending);

    Reservation savedReservation = reservationRepository.save(reservation);
    return reservationMapper.toResponse(savedReservation);
  }

  @Override
  @Transactional
  public void deleteReservation(Integer id) {
    if (!reservationRepository.existsById(id)) {
      throw new EntityNotFoundException("Запись с ID " + id + " не найдена");
    }
    reservationRepository.deleteById(id);
  }

  @Override
  public Reservation getReservationEntityById(Integer id) {
    return reservationRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Запись с ID " + id + " не найдена"));
  }

  @Override
  @Transactional
  public Reservation updateReservationStatus(Integer id, ReservationStatus newStatus) {
    Reservation reservation = getReservationEntityById(id);
    reservation.setStatus(newStatus);
    return reservation;
  }

  @Scheduled(fixedRate = 86400000)
  @Transactional
  public void autoCancelExpiredReservations() {
    reservationRepository.cancelExpiredReservations();
  }
}