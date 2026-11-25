package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.dto.OverdueReservationProjection;
import com.kutepow.car_rental_service.dto.ReservationCreateRequest;
import com.kutepow.car_rental_service.dto.ReservationResponse;
import com.kutepow.car_rental_service.dto.UserReservationProjection;
import com.kutepow.car_rental_service.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

  private final ReservationService reservationService;

  @GetMapping
  public ResponseEntity<List<ReservationResponse>> getAllReservations() {
    return ResponseEntity.ok(reservationService.getAllReservations());
  }

  @GetMapping("/current-user")
  public ResponseEntity<List<UserReservationProjection>> searchUserReservations(
      @RequestParam(required = false) Integer id,
      @RequestParam(required = false) String status
  ) {
    return ResponseEntity.ok(reservationService.searchUserReservation(id, status));
  }

  @GetMapping("/overdue")
  public ResponseEntity<List<OverdueReservationProjection>> getOverdueReservations() {
    return ResponseEntity.ok(reservationService.searchOverdueReservation());
  }

  @GetMapping("/{id}")
  public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Integer id) {
    return ResponseEntity.ok(reservationService.getReservationById(id));
  }

  @PostMapping
  public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody ReservationCreateRequest request) {
    ReservationResponse created = reservationService.createReservation(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteReservation(@PathVariable Integer id) {
    reservationService.deleteReservation(id);
    return ResponseEntity.noContent().build();
  }
}
