package com.financetracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class BudgetDto {
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "Budget amount is required")
        @DecimalMin(value = "0.01", message = "Budget amount must be greater than 0")
        private BigDecimal amount;
        
        @NotNull(message = "Budget month is required")
        private YearMonth budgetMonth;
        
        @NotNull(message = "Category ID is required")
        private Long categoryId;
        
        private Boolean alertsEnabled = true;
        
        private BigDecimal alertThreshold = new BigDecimal("0.8");
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        @NotNull(message = "Budget amount is required")
        @DecimalMin(value = "0.01", message = "Budget amount must be greater than 0")
        private BigDecimal amount;
        
        private Boolean alertsEnabled;
        
        private BigDecimal alertThreshold;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetResponse {
        private Long id;
        private BigDecimal amount;
        private YearMonth budgetMonth;
        private BigDecimal spentAmount;
        private BigDecimal remainingAmount;
        private CategoryDto.CategoryResponse category;
        private Boolean alertsEnabled;
        private BigDecimal alertThreshold;
        private BigDecimal usagePercentage;
        private Boolean isOverBudget;
        private Boolean shouldAlert;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetSummary {
        private BigDecimal totalBudget;
        private BigDecimal totalSpent;
        private BigDecimal totalRemaining;
        private Long activeBudgets;
        private Long overBudgetCount;
        private Long alertCount;
    }
}
