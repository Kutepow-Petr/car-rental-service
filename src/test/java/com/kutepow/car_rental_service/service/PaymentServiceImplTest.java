package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.PaymentCreateRequest;
import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.entity.Payment;
import com.kutepow.car_rental_service.entity.PaymentMethod;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;
import com.kutepow.car_rental_service.mapper.PaymentMapper;
import com.kutepow.car_rental_service.repository.PaymentRepository;
import com.kutepow.car_rental_service.service.impl.PaymentServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

  @Mock
  private PaymentRepository paymentRepository;

  @Mock
  private PaymentMapper paymentMapper;

  @Mock
  private ReservationService reservationService;

  @InjectMocks
  private PaymentServiceImpl paymentService;

  private Reservation reservation;
  private PaymentCreateRequest request;
  private PaymentResponse response;

  @BeforeEach
  void setUp() {
    reservation = new Reservation();
    reservation.setId(1);
    reservation.setStatus(ReservationStatus.pending);
    reservation.setTotalPrice(new BigDecimal("100.00"));

    request = new PaymentCreateRequest(1, new BigDecimal("100.00"), "CARD");
    response = new PaymentResponse(
        5,
        1,
        new BigDecimal("100.00"),
        "card",
        null
    );
  }

  @Test
  void processPayment_WhenRequestIsValid_ShouldSavePaymentAndActivateReservation() {
    when(reservationService.getReservationEntityById(1)).thenReturn(reservation);
    when(paymentRepository.existsByReservationId(1)).thenReturn(false);
    when(paymentRepository.save(any(Payment.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(paymentMapper.toResponse(any(Payment.class))).thenReturn(response);

    PaymentResponse actual = paymentService.processPayment(request);

    assertSame(response, actual);
    assertEquals(ReservationStatus.active, reservation.getStatus());

    ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
    verify(paymentRepository).save(paymentCaptor.capture());
    Payment savedPayment = paymentCaptor.getValue();
    assertSame(reservation, savedPayment.getReservation());
    assertEquals(new BigDecimal("100.00"), savedPayment.getAmount());
    assertEquals(PaymentMethod.card, savedPayment.getPaymentMethod());
  }

  @Test
  void processPayment_WhenReservationIsNotPending_ShouldThrow() {
    reservation.setStatus(ReservationStatus.active);
    when(reservationService.getReservationEntityById(1)).thenReturn(reservation);

    assertThrows(IllegalStateException.class, () -> paymentService.processPayment(request));

    verify(paymentRepository, never()).existsByReservationId(1);
    verify(paymentRepository, never()).save(any(Payment.class));
  }

  @Test
  void processPayment_WhenReservationAlreadyPaid_ShouldThrow() {
    when(reservationService.getReservationEntityById(1)).thenReturn(reservation);
    when(paymentRepository.existsByReservationId(1)).thenReturn(true);

    assertThrows(IllegalStateException.class, () -> paymentService.processPayment(request));
    verify(paymentRepository, never()).save(any(Payment.class));
  }

  @Test
  void processPayment_WhenAmountDoesNotMatchReservation_ShouldThrow() {
    PaymentCreateRequest wrongAmount =
        new PaymentCreateRequest(1, new BigDecimal("99.99"), "CARD");
    when(reservationService.getReservationEntityById(1)).thenReturn(reservation);
    when(paymentRepository.existsByReservationId(1)).thenReturn(false);

    assertThrows(IllegalArgumentException.class, () -> paymentService.processPayment(wrongAmount));
    verify(paymentRepository, never()).save(any(Payment.class));
  }

  @Test
  void getPaymentById_WhenExists_ShouldReturnMappedResponse() {
    Payment payment = new Payment();
    when(paymentRepository.findById(5)).thenReturn(Optional.of(payment));
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    assertSame(response, paymentService.getPaymentById(5));
    verify(paymentMapper).toResponse(payment);
  }

  @Test
  void getPaymentById_WhenMissing_ShouldThrow() {
    when(paymentRepository.findById(999)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> paymentService.getPaymentById(999));
  }

  @Test
  void getPaymentByReservationId_ShouldMapAllPayments() {
    Payment first = new Payment();
    Payment second = new Payment();
    PaymentResponse firstResponse = new PaymentResponse(1, 1, BigDecimal.TEN, "card", null);
    PaymentResponse secondResponse = new PaymentResponse(2, 1, BigDecimal.TEN, "cash", null);
    when(paymentRepository.findByReservationId(1)).thenReturn(List.of(first, second));
    when(paymentMapper.toResponse(first)).thenReturn(firstResponse);
    when(paymentMapper.toResponse(second)).thenReturn(secondResponse);

    assertEquals(
        List.of(firstResponse, secondResponse),
        paymentService.getPaymentByReservationId(1)
    );
  }

  @Test
  void getAllPayments_ShouldMapAllPayments() {
    Payment payment = new Payment();
    when(paymentRepository.findAll()).thenReturn(List.of(payment));
    when(paymentMapper.toResponse(payment)).thenReturn(response);

    assertEquals(List.of(response), paymentService.getAllPayments());
    verify(paymentRepository).findAll();
  }
}
