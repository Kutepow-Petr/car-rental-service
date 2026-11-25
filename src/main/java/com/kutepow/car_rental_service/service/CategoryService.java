package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.entity.Category;

import java.util.List;

public interface CategoryService {

  List<Category> getAllCategories();

  Category getCategoryById(Integer id);

  List<Category> getCategoriesByName(String name);

  Category createCategory(Category category);

  void deleteCategory(Integer id);
}

