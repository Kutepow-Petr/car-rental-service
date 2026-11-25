package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.entity.Manufacturer;
import com.kutepow.car_rental_service.repository.ManufacturerRepository;
import com.kutepow.car_rental_service.service.impl.ManufacturerServiceImpl;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

  @Mock
  private ManufacturerRepository manufacturerRepository;

  @InjectMocks
  private ManufacturerServiceImpl manufacturerService;

  private Manufacturer manufacturer;

  @BeforeEach
  void setUp() {
    manufacturer = new Manufacturer();
    manufacturer.setId(3);
    manufacturer.setName("Toyota");
    manufacturer.setCountry("Japan");
  }

  @Test
  void getAllManufacturers_ShouldReturnRepositoryResult() {
    List<Manufacturer> expected = List.of(manufacturer);
    when(manufacturerRepository.findAll()).thenReturn(expected);

    assertSame(expected, manufacturerService.getAllManufacturers());
    verify(manufacturerRepository).findAll();
  }

  @Test
  void getManufacturerById_WhenExists_ShouldReturnManufacturer() {
    when(manufacturerRepository.findById(3)).thenReturn(Optional.of(manufacturer));

    assertSame(manufacturer, manufacturerService.getManufacturerById(3));
    verify(manufacturerRepository).findById(3);
  }

  @Test
  void getManufacturerById_WhenMissing_ShouldThrow() {
    when(manufacturerRepository.findById(999)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> manufacturerService.getManufacturerById(999));
  }

  @Test
  void searchManufacturers_WithNameAndCountry_ShouldUseCombinedQuery() {
    when(manufacturerRepository
        .findByNameContainingIgnoreCaseAndCountryContainingIgnoreCase("toy", "jap"))
        .thenReturn(List.of(manufacturer));

    assertEquals(
        List.of(manufacturer),
        manufacturerService.searchManufacturers("toy", "jap")
    );
    verify(manufacturerRepository)
        .findByNameContainingIgnoreCaseAndCountryContainingIgnoreCase("toy", "jap");
  }

  @Test
  void searchManufacturers_WithOnlyName_ShouldUseNameQuery() {
    when(manufacturerRepository.findByNameContainingIgnoreCase("toy"))
        .thenReturn(List.of(manufacturer));

    assertEquals(List.of(manufacturer), manufacturerService.searchManufacturers("toy", null));
    verify(manufacturerRepository).findByNameContainingIgnoreCase("toy");
  }

  @Test
  void searchManufacturers_WithOnlyCountry_ShouldUseCountryQuery() {
    when(manufacturerRepository.findByCountryContainingIgnoreCase("jap"))
        .thenReturn(List.of(manufacturer));

    assertEquals(List.of(manufacturer), manufacturerService.searchManufacturers(null, "jap"));
    verify(manufacturerRepository).findByCountryContainingIgnoreCase("jap");
  }

  @Test
  void searchManufacturers_WithoutFilters_ShouldReturnAll() {
    when(manufacturerRepository.findAll()).thenReturn(List.of(manufacturer));

    assertEquals(List.of(manufacturer), manufacturerService.searchManufacturers(" ", null));
    verify(manufacturerRepository).findAll();
  }

  @Test
  void createManufacturer_WhenNameIsFree_ShouldClearIdAndSave() {
    when(manufacturerRepository.existsByNameIgnoreCase("Toyota")).thenReturn(false);
    when(manufacturerRepository.save(manufacturer)).thenReturn(manufacturer);

    Manufacturer actual = manufacturerService.createManufacturer(manufacturer);

    assertSame(manufacturer, actual);
    assertNull(manufacturer.getId());
    verify(manufacturerRepository).save(manufacturer);
  }

  @Test
  void createManufacturer_WhenNameAlreadyExists_ShouldThrow() {
    when(manufacturerRepository.existsByNameIgnoreCase("Toyota")).thenReturn(true);

    assertThrows(
        IllegalArgumentException.class,
        () -> manufacturerService.createManufacturer(manufacturer)
    );
    verify(manufacturerRepository, never()).save(any(Manufacturer.class));
  }

  @Test
  void deleteManufacturer_WhenExists_ShouldDeleteById() {
    when(manufacturerRepository.existsById(3)).thenReturn(true);

    manufacturerService.deleteManufacturer(3);

    verify(manufacturerRepository).deleteById(3);
  }

  @Test
  void deleteManufacturer_WhenMissing_ShouldThrow() {
    when(manufacturerRepository.existsById(999)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> manufacturerService.deleteManufacturer(999));
    verify(manufacturerRepository, never()).deleteById(999);
  }
}
