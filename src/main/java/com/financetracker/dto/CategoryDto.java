package com.financetracker.dto;

import com.financetracker.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class CategoryDto {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "Category name is required")
        private String name;
        
        private String description;
        
        @NotNull(message = "Transaction type is required")
        private Category.TransactionType type;
        
        private String color = "#007bff";
        
        private String icon = "💰";
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotBlank(message = "Category name is required")
        private String name;
        
        private String description;
        
        @NotNull(message = "Transaction type is required")
        private Category.TransactionType type;
        
        private String color;
        
        private String icon;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryResponse {
        private Long id;
        private String name;
        private String description;
        private Category.TransactionType type;
        private String color;
        private String icon;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
