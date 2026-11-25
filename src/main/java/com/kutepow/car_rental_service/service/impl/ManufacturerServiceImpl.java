package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.entity.Manufacturer;
import com.kutepow.car_rental_service.repository.ManufacturerRepository;
import com.kutepow.car_rental_service.service.ManufacturerService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.TransactionScoped;
import jakarta.transaction.Transactional;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Transactional
public class ManufacturerServiceImpl implements ManufacturerService {

  private final ManufacturerRepository manufacturerRepository;

  @Override
  public List<Manufacturer> getAllManufacturers() {
    return manufacturerRepository.findAll();
  }

  @Override
  public Manufacturer getManufacturerById(Integer id) {
    return manufacturerRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Производитель с ID " + id + " не найден"));
  }

  @Override
  public List<Manufacturer> searchManufacturers(String name, String country) {
    boolean hasName = name != null && !name.isBlank();
    boolean hasCountry = country != null && !country.isBlank();

    if (hasName && hasCountry) {
      return manufacturerRepository.findByNameContainingIgnoreCaseAndCountryContainingIgnoreCase(name, country);
    }
    if (hasName) {
      return manufacturerRepository.findByNameContainingIgnoreCase(name);
    }
    if (hasCountry) {
      return manufacturerRepository.findByCountryContainingIgnoreCase(country);
    }
    return manufacturerRepository.findAll();
  }

  @Override
  @Transactional
  public Manufacturer createManufacturer(Manufacturer manufacturer) {
    if (manufacturerRepository.existsByNameIgnoreCase(manufacturer.getName())) {
      throw new IllegalArgumentException("Производитель '" + manufacturer.getName() + "' уже существует");
    }
    manufacturer.setId(null);
    return manufacturerRepository.save(manufacturer);
  }

  @Override
  @Transactional
  public void deleteManufacturer(Integer id) {
    if (!manufacturerRepository.existsById(id)) {
      throw new EntityNotFoundException("Производитель с ID " + id + " не найден");
    }
    manufacturerRepository.deleteById(id);
  }
}
