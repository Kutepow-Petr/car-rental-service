package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.PaymentCreateRequest;
import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.dto.ReservationResponse;

import java.util.List;

public interface PaymentService {

  PaymentResponse processPayment(PaymentCreateRequest request);

  PaymentResponse getPaymentById(Integer id);

  List<PaymentResponse> getPaymentByReservationId(Integer reservationId);

  List<PaymentResponse> getAllPayments();
}
