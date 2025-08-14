package com.financetracker.repository;

import com.financetracker.entity.Budget;
import com.financetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    List<Budget> findByUser(User user);
    
    List<Budget> findByUserAndBudgetMonth(User user, YearMonth budgetMonth);
    
    Optional<Budget> findByUserAndCategoryIdAndBudgetMonth(User user, Long categoryId, YearMonth budgetMonth);
    
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.budgetMonth = :budgetMonth")
    List<Budget> findByUserAndMonth(@Param("user") User user, @Param("budgetMonth") YearMonth budgetMonth);
    
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.alertsEnabled = true AND " +
           "b.spentAmount >= (b.amount * b.alertThreshold)")
    List<Budget> findBudgetsRequiringAlerts(@Param("user") User user);
    
    @Query("SELECT b FROM Budget b WHERE b.user = :user AND b.spentAmount > b.amount")
    List<Budget> findOverBudgets(@Param("user") User user);
    
    Long countByUser(User user);
    
    @Query("SELECT COUNT(b) FROM Budget b WHERE b.user = :user AND b.spentAmount > b.amount")
    Long countOverBudgetsByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(b) FROM Budget b WHERE b.user = :user AND b.alertsEnabled = true AND " +
           "b.spentAmount >= (b.amount * b.alertThreshold)")
    Long countAlertsRequiredByUser(@Param("user") User user);
}
