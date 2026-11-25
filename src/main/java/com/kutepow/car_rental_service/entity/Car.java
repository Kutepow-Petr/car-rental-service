package com.kutepow.car_rental_service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "cars")
@Getter
@Setter
@NoArgsConstructor
public class Car {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private int id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "manufacturer_id", nullable = false)
  private Manufacturer manufacturer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id", nullable = false)
  private Category category;

  @Column(name = "model", nullable = false, length = 100)
  private String model;

  @Column(name = "year", nullable = false)
  private Integer year;

  @Column(name = "license_plate", nullable = false, unique = true, length = 9)
  private String licensePlate;

  @Column(name = "daily_rate", nullable = false, precision = 8, scale = 2)
  private BigDecimal dailyRate;

  @Column(name = "deposit_amount", nullable = false, precision = 8, scale = 2)
  private BigDecimal depositAmount;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private CarStatus status = CarStatus.available;
}