package com.kutepow.car_rental_service.controller;

import com.kutepow.car_rental_service.entity.Category;
import com.kutepow.car_rental_service.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

  private final CategoryService categoryService;

  @GetMapping
  public ResponseEntity<List<Category>> getAllCategories() {
    return ResponseEntity.ok(categoryService.getAllCategories());
  }

  @GetMapping("/{id}")
  public ResponseEntity<Category> getCategoryById(@PathVariable Integer id) {
    return ResponseEntity.ok(categoryService.getCategoryById(id));
  }

  @GetMapping("/search")
  public ResponseEntity<List<Category>> getCategoryByName(@RequestParam String name) {
    return ResponseEntity.ok(categoryService.getCategoriesByName(name));
  }

  @PostMapping
  public ResponseEntity<Category> createCategory(@Valid @RequestBody Category request) {
    Category created = categoryService.createCategory(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
    categoryService.deleteCategory(id);
    return ResponseEntity.noContent().build();
  }
}
