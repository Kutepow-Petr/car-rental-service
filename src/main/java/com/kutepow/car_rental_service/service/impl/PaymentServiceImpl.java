package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.dto.PaymentCreateRequest;
import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.entity.Payment;
import com.kutepow.car_rental_service.entity.PaymentMethod;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;
import com.kutepow.car_rental_service.mapper.PaymentMapper;
import com.kutepow.car_rental_service.repository.PaymentRepository;
import com.kutepow.car_rental_service.service.PaymentService;
import com.kutepow.car_rental_service.service.ReservationService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

  private final PaymentRepository paymentRepository;
  private final PaymentMapper paymentMapper;
  private final ReservationService reservationService;

  @Override
  @Transactional
  public PaymentResponse processPayment(PaymentCreateRequest request) {
    Reservation reservation = reservationService.getReservationEntityById(request.reservationId());

    if (reservation.getStatus() != ReservationStatus.pending) {
      throw new IllegalStateException("Оплата невозможна: текущий статус брони - " + reservation.getStatus());
    }

    if (paymentRepository.existsByReservationId(reservation.getId())) {
      throw new IllegalStateException("Данное бронирование уже оплачено");
    }

    if (request.amount().compareTo(reservation.getTotalPrice()) != 0) {
      throw new IllegalArgumentException(
          "Неверная сумма оплаты. Ожидалось: " + reservation.getTotalPrice() + ", получено: " + request.amount()
      );
    }

    Payment payment = new Payment();
    payment.setReservation(reservation);
    payment.setAmount(request.amount());
    payment.setPaymentMethod(PaymentMethod.valueOf(request.paymentMethod().toLowerCase()));
    payment.setPaidAt(LocalDateTime.now());

    Payment savedPayment = paymentRepository.save(payment);

    reservation.setStatus(ReservationStatus.active);

    return paymentMapper.toResponse(savedPayment);
  }

  @Override
  public PaymentResponse getPaymentById(Integer id) {
    Payment payment = paymentRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Платёж с ID " + id + " не найден"));
    return paymentMapper.toResponse(payment);
  }

  @Override
  public List<PaymentResponse> getPaymentByReservationId(Integer reservationId) {
    return paymentRepository.findByReservationId(reservationId)
        .stream()
        .map(paymentMapper::toResponse)
        .toList();
  }

  @Override
  public List<PaymentResponse> getAllPayments() {
    return paymentRepository.findAll()
        .stream()
        .map(paymentMapper::toResponse)
        .toList();
  }
}
