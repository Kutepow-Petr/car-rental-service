package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.entity.Manufacturer;
import com.kutepow.car_rental_service.service.ManufacturerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

  private final ManufacturerService manufacturerService;

  @GetMapping
  public ResponseEntity<List<Manufacturer>> getAllManufacturer() {
    return ResponseEntity.ok(manufacturerService.getAllManufacturers());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Manufacturer> getManufacturerById(@PathVariable Integer id) {
    return ResponseEntity.ok(manufacturerService.getManufacturerById(id));
  }

  @GetMapping("/search")
  public ResponseEntity<List<Manufacturer>> searchManufacturers(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) String country
  ) {
    return ResponseEntity.ok(manufacturerService.searchManufacturers(name, country));
  }

  @PostMapping
  public ResponseEntity<Manufacturer> createManufacturer(@Valid @RequestBody Manufacturer request) {
    Manufacturer created = manufacturerService.createManufacturer(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteManufacturer(@PathVariable Integer id) {
    manufacturerService.deleteManufacturer(id);
    return ResponseEntity.noContent().build();
  }
}
