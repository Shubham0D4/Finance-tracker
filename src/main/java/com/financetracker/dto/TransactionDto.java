package com.financetracker.dto;

import com.financetracker.entity.Transaction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransactionDto {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        private BigDecimal amount;
        
        private String description;
        
        @NotNull(message = "Transaction date is required")
        private LocalDate transactionDate;
        
        @NotNull(message = "Transaction type is required")
        private Transaction.TransactionType type;
        
        @NotNull(message = "Category ID is required")
        private Long categoryId;
        
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        private BigDecimal amount;
        
        private String description;
        
        @NotNull(message = "Transaction date is required")
        private LocalDate transactionDate;
        
        @NotNull(message = "Transaction type is required")
        private Transaction.TransactionType type;
        
        @NotNull(message = "Category ID is required")
        private Long categoryId;
        
        private String notes;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionResponse {
        private Long id;
        private BigDecimal amount;
        private String description;
        private LocalDate transactionDate;
        private Transaction.TransactionType type;
        private CategoryDto.CategoryResponse category;
        private String receiptUrl;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionSummary {
        private BigDecimal totalIncome;
        private BigDecimal totalExpenses;
        private BigDecimal netAmount;
        private Long totalTransactions;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlySummary {
        private String month;
        private BigDecimal totalIncome;
        private BigDecimal totalExpenses;
        private BigDecimal netAmount;
        private Long transactionCount;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategorySummary {
        private Long categoryId;
        private String categoryName;
        private String categoryIcon;
        private String categoryColor;
        private BigDecimal totalAmount;
        private Long transactionCount;
        private BigDecimal percentage;
    }
}
