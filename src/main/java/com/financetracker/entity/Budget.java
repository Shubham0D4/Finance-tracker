package com.financetracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

@Entity
@Table(name = "budgets", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "category_id", "budget_month"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Budget {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Budget amount is required")
    @DecimalMin(value = "0.01", message = "Budget amount must be greater than 0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    
    @NotNull(message = "Budget month is required")
    @Column(nullable = false)
    private YearMonth budgetMonth;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal spentAmount = BigDecimal.ZERO;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal remainingAmount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @Column(nullable = false)
    private Boolean alertsEnabled = true;
    
    @Column(nullable = false)
    private BigDecimal alertThreshold = new BigDecimal("0.8"); // Alert at 80%
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    @PreUpdate
    private void calculateRemainingAmount() {
        this.remainingAmount = this.amount.subtract(this.spentAmount);
    }
    
    public boolean isOverBudget() {
        return spentAmount.compareTo(amount) > 0;
    }
    
    public boolean shouldAlert() {
        if (!alertsEnabled) {
            return false;
        }
        BigDecimal threshold = amount.multiply(alertThreshold);
        return spentAmount.compareTo(threshold) >= 0;
    }
    
    public BigDecimal getUsagePercentage() {
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return spentAmount.divide(amount, 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"));
    }
}
