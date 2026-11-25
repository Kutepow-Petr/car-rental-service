package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.entity.Manufacturer;

import java.util.List;

public interface ManufacturerService {

  List<Manufacturer> getAllManufacturers();

  Manufacturer getManufacturerById(Integer id);

  List<Manufacturer> searchManufacturers(String name, String country);

  Manufacturer createManufacturer(Manufacturer manufacturer);

  void deleteManufacturer(Integer id);
}
