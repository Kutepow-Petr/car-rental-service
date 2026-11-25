package com.kutepow.car_rental_service.mapper;

import com.kutepow.car_rental_service.dto.PaymentCreateRequest;
import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.dto.ReservationCreateRequest;
import com.kutepow.car_rental_service.entity.Payment;
import com.kutepow.car_rental_service.entity.PaymentMethod;
import com.kutepow.car_rental_service.entity.Reservation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PaymentMapper {

  public PaymentResponse toResponse(Payment payment) {
    return new PaymentResponse(
        payment.getId(),
        payment.getReservation().getId(),
        payment.getAmount(),
        payment.getPaymentMethod().name(),
        payment.getPaidAt()
    );
  }

  public Payment toEntity(PaymentCreateRequest request, Reservation reservation) {
    Payment payment = new Payment();
    payment.setReservation(reservation);
    payment.setAmount(request.amount());
    payment.setPaymentMethod(PaymentMethod.valueOf(request.paymentMethod()));
    payment.setPaidAt(LocalDateTime.now());
    return payment;
  }
}
