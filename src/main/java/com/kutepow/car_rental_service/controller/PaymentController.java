package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.dto.PaymentCreateRequest;
import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @GetMapping("/{id}")
  public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Integer id) {
    return ResponseEntity.ok(paymentService.getPaymentById(id));
  }

  @GetMapping
  public ResponseEntity<List<PaymentResponse>> getAllPayments() {
    return ResponseEntity.ok(paymentService.getAllPayments());
  }

  @GetMapping("/search")
  public ResponseEntity<List<PaymentResponse>> searchPaymentByReservationId(@RequestParam Integer reservationId) {
    return ResponseEntity.ok(paymentService.getPaymentByReservationId(reservationId));
  }

  @PostMapping
  public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentCreateRequest request) {
    PaymentResponse created = paymentService.processPayment(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }
}
