package com.kutepow.car_rental_service.repository;

import com.kutepow.car_rental_service.dto.OverdueReservationProjection;
import com.kutepow.car_rental_service.dto.UserReservationProjection;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Integer> {

  @Query(value = """
      SELECT * FROM fn_get_reservations_by_user_id_and_status(
          CAST(:user_id AS INT),
          CAST(:status AS VARCHAR)
      )
      """, nativeQuery = true)
  List<UserReservationProjection> findReservationsByUserIdAndStatus(
      @Param("user_id") Integer userId,
      @Param("status") String status
  );

  @Query(value = "SELECT * FROM fn_get_overdue_reservations()", nativeQuery = true)
  List<OverdueReservationProjection> findOverdueReservations();

  @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.car.id = :carId
          AND r.status IN ('pending', 'active')
          AND r.startDate < :endDate
          AND r.endDate > :startDate
        """)
  boolean existsOverlappingReservation(
      @Param("carId") Integer carId,
      @Param("startDate") LocalDateTime startDate,
      @Param("endDate") LocalDateTime endDate
  );

  boolean existsByUserId(Integer userId);

  boolean existsByCarId(Integer carId);

  List<Reservation> findByUserId(Integer userId);

  List<Reservation> findByCarId(Integer carId);

  List<Reservation> findByStatus(ReservationStatus status);

  @Modifying(clearAutomatically = true)
  @Query(value = "SELECT fn_cancel_expired_reservations()", nativeQuery = true)
  int cancelExpiredReservations();
}