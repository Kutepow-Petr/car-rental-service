package com.kutepow.car_rental_service.service.impl;

import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.repository.CategoryRepository;
import com.kutepow.car_rental_service.service.CategoryService;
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
public class CategoryServiceImpl implements CategoryService {

  private final CategoryRepository categoryRepository;

  @Override
  public List<Category> getAllCategories() {
    return categoryRepository.findAll();
  }

  @Override
  public Category getCategoryById(Integer id) {
    return categoryRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Категория с ID " + id + " не найдена"));
  }

  @Override
  public List<Category> getCategoriesByName(String name) {
    return categoryRepository.findByNameContainingIgnoreCase(name);
  }

  @Override
  @Transactional
  public Category createCategory(Category category) {
    if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
      throw new IllegalArgumentException("Категория \'" + category.getName() + "\' уже существует");
    }
    category.setId(null);
    return categoryRepository.save(category);
  }

  @Override
  @Transactional
  public void deleteCategory(Integer id) {
    if (!categoryRepository.existsById(id)) {
      throw new EntityNotFoundException("Категория с ID " + id + " не найдена");
    }
    categoryRepository.deleteById(id);
  }
}
