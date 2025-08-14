package com.financetracker.service;

import com.financetracker.dto.CategoryDto;
import com.financetracker.entity.Category;
import com.financetracker.exception.BadRequestException;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.repository.CategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Transactional(readOnly = true)
    public List<CategoryDto.CategoryResponse> getAllCategories() {
        List<Category> categories = categoryRepository.findAllByOrderByTypeAscNameAsc();
        return categories.stream()
                .map(category -> modelMapper.map(category, CategoryDto.CategoryResponse.class))
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CategoryDto.CategoryResponse> getCategoriesByType(Category.TransactionType type) {
        List<Category> categories = categoryRepository.findByType(type);
        return categories.stream()
                .map(category -> modelMapper.map(category, CategoryDto.CategoryResponse.class))
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CategoryDto.CategoryResponse getCategoryById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        
        return modelMapper.map(category, CategoryDto.CategoryResponse.class);
    }
    
    public CategoryDto.CategoryResponse createCategory(CategoryDto.CreateRequest createRequest) {
        // Check if category name already exists
        if (categoryRepository.existsByName(createRequest.getName())) {
            throw new BadRequestException("Category name already exists: " + createRequest.getName());
        }
        
        Category category = modelMapper.map(createRequest, Category.class);
        Category savedCategory = categoryRepository.save(category);
        
        return modelMapper.map(savedCategory, CategoryDto.CategoryResponse.class);
    }
    
    public CategoryDto.CategoryResponse updateCategory(Long categoryId, CategoryDto.UpdateRequest updateRequest) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        
        // Check if the new name conflicts with existing category (excluding current one)
        if (!category.getName().equals(updateRequest.getName()) && 
            categoryRepository.existsByName(updateRequest.getName())) {
            throw new BadRequestException("Category name already exists: " + updateRequest.getName());
        }
        
        category.setName(updateRequest.getName());
        category.setDescription(updateRequest.getDescription());
        category.setType(updateRequest.getType());
        category.setColor(updateRequest.getColor());
        category.setIcon(updateRequest.getIcon());
        
        Category updatedCategory = categoryRepository.save(category);
        return modelMapper.map(updatedCategory, CategoryDto.CategoryResponse.class);
    }
    
    public void deleteCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        
        // Note: In a real application, you might want to check if this category
        // has associated transactions or budgets before deleting
        categoryRepository.delete(category);
    }
    
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}
