package com.kutepow.car_rental_service.service;

import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.repository.CategoryRepository;
import com.kutepow.car_rental_service.service.impl.CategoryServiceImpl;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

  @Mock
  private CategoryRepository categoryRepository;

  @InjectMocks
  private CategoryServiceImpl categoryService;

  private Category category;

  @BeforeEach
  void setUp() {
    category = new Category();
    category.setId(7);
    category.setName("Sedan");
    category.setDescription("Passenger cars");
  }

  @Test
  void getAllCategories_ShouldReturnRepositoryResult() {
    List<Category> expected = List.of(category);
    when(categoryRepository.findAll()).thenReturn(expected);

    assertSame(expected, categoryService.getAllCategories());
    verify(categoryRepository).findAll();
  }

  @Test
  void getCategoryById_WhenExists_ShouldReturnCategory() {
    when(categoryRepository.findById(7)).thenReturn(Optional.of(category));

    assertSame(category, categoryService.getCategoryById(7));
    verify(categoryRepository).findById(7);
  }

  @Test
  void getCategoryById_WhenMissing_ShouldThrow() {
    when(categoryRepository.findById(999)).thenReturn(Optional.empty());

    assertThrows(EntityNotFoundException.class, () -> categoryService.getCategoryById(999));
  }

  @Test
  void getCategoriesByName_ShouldUseCaseInsensitiveSearch() {
    when(categoryRepository.findByNameContainingIgnoreCase("sed"))
        .thenReturn(List.of(category));

    assertEquals(List.of(category), categoryService.getCategoriesByName("sed"));
    verify(categoryRepository).findByNameContainingIgnoreCase("sed");
  }

  @Test
  void createCategory_WhenNameIsFree_ShouldClearIdAndSave() {
    when(categoryRepository.existsByNameIgnoreCase("Sedan")).thenReturn(false);
    when(categoryRepository.save(category)).thenReturn(category);

    Category actual = categoryService.createCategory(category);

    assertSame(category, actual);
    assertNull(category.getId());
    verify(categoryRepository).save(category);
  }

  @Test
  void createCategory_WhenNameAlreadyExists_ShouldThrow() {
    when(categoryRepository.existsByNameIgnoreCase("Sedan")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory(category));

    verify(categoryRepository, never()).save(any(Category.class));
  }

  @Test
  void deleteCategory_WhenExists_ShouldDeleteById() {
    when(categoryRepository.existsById(7)).thenReturn(true);

    categoryService.deleteCategory(7);

    verify(categoryRepository).deleteById(7);
  }

  @Test
  void deleteCategory_WhenMissing_ShouldThrow() {
    when(categoryRepository.existsById(999)).thenReturn(false);

    assertThrows(EntityNotFoundException.class, () -> categoryService.deleteCategory(999));
    verify(categoryRepository, never()).deleteById(999);
  }
}
