package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.dto.OverdueReservationProjection;
import com.kutepow.car_rental_service.dto.ReservationCreateRequest;
import com.kutepow.car_rental_service.dto.ReservationResponse;
import com.kutepow.car_rental_service.dto.UserReservationProjection;
import com.kutepow.car_rental_service.entity.Car;
import com.kutepow.car_rental_service.entity.CarStatus;
import com.kutepow.car_rental_service.entity.Reservation;
import com.kutepow.car_rental_service.entity.ReservationStatus;
import com.kutepow.car_rental_service.entity.User;
import com.kutepow.car_rental_service.mapper.ReservationMapper;
import com.kutepow.car_rental_service.repository.ReservationRepository;
import com.kutepow.car_rental_service.service.impl.ReservationServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

  @Mock
  private ReservationRepository reservationRepository;

  @Mock
  private ReservationMapper reservationMapper;

  @Mock
  private UserService userService;

  @Mock
  private CarService carService;

  @InjectMocks
  private ReservationServiceImpl reservationService;

  private User user;
  private Car car;
  private LocalDateTime startDate;
  private LocalDateTime endDate;
  private ReservationCreateRequest request;
  private ReservationResponse response;

  @BeforeEach
  void setUp() {
    user = new User();
    user.setId(10);

    car = new Car();
    car.setId(20);
    car.setModel("Camry");
    car.setDailyRate(new BigDecimal("50.00"));
    car.setStatus(CarStatus.available);

    startDate = LocalDateTime.of(2030, 1, 1, 10, 0);
    endDate = LocalDateTime.of(2030, 1, 3, 10, 0);
    request = new ReservationCreateRequest(
        10,
        20,
        startDate,
        endDate,
        BigDecimal.ZERO
    );
    response = new ReservationResponse(
        30,
        20,
        "Camry",
        startDate,
        endDate,
        new BigDecimal("100.00"),
        "pending",
        null
    );
  }

  @Test
  void searchUserReservation_ShouldDelegateToRepository() {
    List<UserReservationProjection> expected =
        List.of(Mockito.mock(UserReservationProjection.class));
    when(reservationRepository.findReservationsByUserIdAndStatus(10, "active"))
        .thenReturn(expected);

    assertSame(expected, reservationService.searchUserReservation(10, "active"));
    verify(reservationRepository).findReservationsByUserIdAndStatus(10, "active");
  }

  @Test
  void searchOverdueReservation_ShouldDelegateToRepository() {
    List<OverdueReservationProjection> expected =
        List.of(Mockito.mock(OverdueReservationProjection.class));
    when(reservationRepository.findOverdueReservations()).thenReturn(expected);

    assertSame(expected, reservationService.searchOverdueReservation());
    verify(reservationRepository).findOverdueReservations();
  }

  @Test
  void getAllReservations_ShouldMapAllEntities() {
    Reservation reservation = new Reservation();
    when(reservationRepository.findAll()).thenReturn(List.of(reservation));
    when(reservationMapper.toResponse(reservation)).thenReturn(response);

    assertEquals(List.of(response), reservationService.getAllReservations());
    verify(reservationMapper).toResponse(reservation);
  }

  @Test
  void getReservationById_WhenExists_ShouldReturnMappedResponse() {
    Reservation reservation = new Reservation();
    when(reservationRepository.findById(30)).thenReturn(Optional.of(reservation));
    when(reservationMapper.toResponse(reservation)).thenReturn(response);

    assertSame(response, reservationService.getReservationById(30));
    verify(reservationMapper).toResponse(reservation);
  }

  @Test
  void getReservationById_WhenMissing_ShouldThrow() {
    when(reservationRepository.findById(999)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> reservationService.getReservationById(999));
  }

  @Test
  void createReservation_WhenDatesAndCarAreAvailable_ShouldCalculatePriceAndSave() {
    when(userService.getUserEntityById(10)).thenReturn(user);
    when(carService.getCarEntityById(20)).thenReturn(car);
    when(reservationRepository.existsOverlappingReservation(20, startDate, endDate))
        .thenReturn(false);
    when(reservationRepository.save(any(Reservation.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(reservationMapper.toResponse(any(Reservation.class))).thenReturn(response);

    ReservationResponse actual = reservationService.createReservation(request);

    assertSame(response, actual);
    ArgumentCaptor<Reservation> captor = ArgumentCaptor.forClass(Reservation.class);
    verify(reservationRepository).save(captor.capture());
    Reservation saved = captor.getValue();
    assertSame(user, saved.getUser());
    assertSame(car, saved.getCar());
    assertEquals(new BigDecimal("100.00"), saved.getTotalPrice());
    assertEquals(ReservationStatus.pending, saved.getStatus());
  }

  @Test
  void createReservation_WhenEndDateIsNotAfterStartDate_ShouldThrow() {
    ReservationCreateRequest invalidRequest = new ReservationCreateRequest(
        10, 20, startDate, startDate, BigDecimal.ZERO
    );

    assertThrows(
        IllegalArgumentException.class,
        () -> reservationService.createReservation(invalidRequest)
    );
    verifyNoInteractions(userService, carService, reservationRepository, reservationMapper);
  }

  @Test
  void createReservation_WhenCarIsInMaintenance_ShouldThrow() {
    car.setStatus(CarStatus.maintenance);
    when(userService.getUserEntityById(10)).thenReturn(user);
    when(carService.getCarEntityById(20)).thenReturn(car);

    assertThrows(IllegalStateException.class, () -> reservationService.createReservation(request));
    verify(reservationRepository, never())
        .existsOverlappingReservation(20, startDate, endDate);
    verify(reservationRepository, never()).save(any(Reservation.class));
  }

  @Test
  void createReservation_WhenDatesOverlapExistingReservation_ShouldThrow() {
    when(userService.getUserEntityById(10)).thenReturn(user);
    when(carService.getCarEntityById(20)).thenReturn(car);
    when(reservationRepository.existsOverlappingReservation(20, startDate, endDate))
        .thenReturn(true);

    assertThrows(IllegalStateException.class, () -> reservationService.createReservation(request));
    verify(reservationRepository, never()).save(any(Reservation.class));
  }

  @Test
  void deleteReservation_WhenExists_ShouldDeleteById() {
    when(reservationRepository.existsById(30)).thenReturn(true);

    reservationService.deleteReservation(30);

    verify(reservationRepository).deleteById(30);
  }

  @Test
  void deleteReservation_WhenMissing_ShouldThrow() {
    when(reservationRepository.existsById(999)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> reservationService.deleteReservation(999));
    verify(reservationRepository, never()).deleteById(999);
  }

  @Test
  void updateReservationStatus_ShouldChangeEntityStatus() {
    Reservation reservation = new Reservation();
    reservation.setStatus(ReservationStatus.pending);
    when(reservationRepository.findById(30)).thenReturn(Optional.of(reservation));

    Reservation actual = reservationService.updateReservationStatus(30, ReservationStatus.completed);

    assertSame(reservation, actual);
    assertEquals(ReservationStatus.completed, actual.getStatus());
  }

  @Test
  void autoCancelExpiredReservations_ShouldCallRepositoryFunction() {
    reservationService.autoCancelExpiredReservations();

    verify(reservationRepository).cancelExpiredReservations();
  }
}
