package com.financetracker.controller;

import com.financetracker.dto.AuthDto;
import com.financetracker.dto.CategoryDto;
import com.financetracker.entity.Category;
import com.financetracker.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
@Tag(name = "Category Management", description = "Category management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<AuthDto.ApiResponse> getAllCategories() {
        List<CategoryDto.CategoryResponse> categories = categoryService.getAllCategories();
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Categories retrieved successfully!", categories);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Get categories by type (INCOME/EXPENSE)")
    public ResponseEntity<AuthDto.ApiResponse> getCategoriesByType(@PathVariable Category.TransactionType type) {
        List<CategoryDto.CategoryResponse> categories = categoryService.getCategoriesByType(type);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Categories retrieved successfully!", categories);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{categoryId}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<AuthDto.ApiResponse> getCategoryById(@PathVariable Long categoryId) {
        CategoryDto.CategoryResponse category = categoryService.getCategoryById(categoryId);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Category retrieved successfully!", category);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    @Operation(summary = "Create a new category (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthDto.ApiResponse> createCategory(@Valid @RequestBody CategoryDto.CreateRequest createRequest) {
        CategoryDto.CategoryResponse category = categoryService.createCategory(createRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Category created successfully!", category);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{categoryId}")
    @Operation(summary = "Update a category (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthDto.ApiResponse> updateCategory(@PathVariable Long categoryId,
                                                             @Valid @RequestBody CategoryDto.UpdateRequest updateRequest) {
        CategoryDto.CategoryResponse category = categoryService.updateCategory(categoryId, updateRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Category updated successfully!", category);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{categoryId}")
    @Operation(summary = "Delete a category (Admin only)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuthDto.ApiResponse> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Category deleted successfully!");
        return ResponseEntity.ok(response);
    }
}
