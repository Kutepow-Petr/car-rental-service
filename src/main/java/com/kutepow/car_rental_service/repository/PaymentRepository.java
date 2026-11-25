package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.dto.PaymentResponse;
import com.kutepow.car_rental_service.entity.Payment;
import com.kutepow.car_rental_service.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Integer> {

  boolean existsByReservationId(Integer reservationId);
  List<Payment> findByReservationId(Integer reservationId);
  List<Payment> findByPaymentMethod(PaymentMethod paymentMethod);
}
