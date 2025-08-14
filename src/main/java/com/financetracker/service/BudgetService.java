package com.financetracker.service;

import com.financetracker.dto.BudgetDto;
import com.financetracker.dto.CategoryDto;
import com.financetracker.entity.Budget;
import com.financetracker.entity.Category;
import com.financetracker.entity.User;
import com.financetracker.exception.BadRequestException;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.repository.BudgetRepository;
import com.financetracker.repository.CategoryRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BudgetService {
    
    @Autowired
    private BudgetRepository budgetRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Transactional(readOnly = true)
    public List<BudgetDto.BudgetResponse> getUserBudgets(Long userId) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findByUser(user);
        return budgets.stream()
                .map(this::convertToBudgetResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BudgetDto.BudgetResponse> getUserBudgetsByMonth(Long userId, YearMonth yearMonth) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findByUserAndBudgetMonth(user, yearMonth);
        return budgets.stream()
                .map(this::convertToBudgetResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public BudgetDto.BudgetResponse getBudgetById(Long userId, Long budgetId) {
        User user = getUserById(userId);
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", budgetId));
        
        // Verify budget belongs to user
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to the user");
        }
        
        return convertToBudgetResponse(budget);
    }
    
    public BudgetDto.BudgetResponse createBudget(Long userId, BudgetDto.CreateRequest createRequest) {
        User user = getUserById(userId);
        Category category = categoryRepository.findById(createRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", createRequest.getCategoryId()));
        
        // Check if budget already exists for this user, category, and month
        Optional<Budget> existingBudget = budgetRepository.findByUserAndCategoryIdAndBudgetMonth(
                user, createRequest.getCategoryId(), createRequest.getBudgetMonth());
        
        if (existingBudget.isPresent()) {
            throw new BadRequestException("Budget already exists for this category in the specified month");
        }
        
        // Only allow budgets for expense categories
        if (category.getType() != Category.TransactionType.EXPENSE) {
            throw new BadRequestException("Budgets can only be created for expense categories");
        }
        
        Budget budget = new Budget();
        budget.setAmount(createRequest.getAmount());
        budget.setBudgetMonth(createRequest.getBudgetMonth());
        budget.setAlertsEnabled(createRequest.getAlertsEnabled());
        budget.setAlertThreshold(createRequest.getAlertThreshold());
        budget.setUser(user);
        budget.setCategory(category);
        
        // Calculate initial spent amount
        updateBudgetSpentAmount(budget);
        
        Budget savedBudget = budgetRepository.save(budget);
        return convertToBudgetResponse(savedBudget);
    }
    
    public BudgetDto.BudgetResponse updateBudget(Long userId, Long budgetId, BudgetDto.UpdateRequest updateRequest) {
        User user = getUserById(userId);
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", budgetId));
        
        // Verify budget belongs to user
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to the user");
        }
        
        budget.setAmount(updateRequest.getAmount());
        budget.setAlertsEnabled(updateRequest.getAlertsEnabled());
        budget.setAlertThreshold(updateRequest.getAlertThreshold());
        
        // Recalculate spent amount
        updateBudgetSpentAmount(budget);
        
        Budget updatedBudget = budgetRepository.save(budget);
        return convertToBudgetResponse(updatedBudget);
    }
    
    public void deleteBudget(Long userId, Long budgetId) {
        User user = getUserById(userId);
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", budgetId));
        
        // Verify budget belongs to user
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Budget does not belong to the user");
        }
        
        budgetRepository.delete(budget);
    }
    
    @Transactional(readOnly = true)
    public BudgetDto.BudgetSummary getBudgetSummary(Long userId) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findByUser(user);
        
        BigDecimal totalBudget = budgets.stream()
                .map(Budget::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalSpent = budgets.stream()
                .map(Budget::getSpentAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalRemaining = totalBudget.subtract(totalSpent);
        
        Long activeBudgets = (long) budgets.size();
        Long overBudgetCount = budgetRepository.countOverBudgetsByUser(user);
        Long alertCount = budgetRepository.countAlertsRequiredByUser(user);
        
        return new BudgetDto.BudgetSummary(totalBudget, totalSpent, totalRemaining, 
                activeBudgets, overBudgetCount, alertCount);
    }
    
    @Transactional(readOnly = true)
    public List<BudgetDto.BudgetResponse> getBudgetsRequiringAlerts(Long userId) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findBudgetsRequiringAlerts(user);
        return budgets.stream()
                .map(this::convertToBudgetResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BudgetDto.BudgetResponse> getOverBudgets(Long userId) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findOverBudgets(user);
        return budgets.stream()
                .map(this::convertToBudgetResponse)
                .collect(Collectors.toList());
    }
    
    public void updateAllBudgetAmounts(Long userId) {
        User user = getUserById(userId);
        List<Budget> budgets = budgetRepository.findByUser(user);
        
        for (Budget budget : budgets) {
            updateBudgetSpentAmount(budget);
            budgetRepository.save(budget);
        }
    }
    
    private void updateBudgetSpentAmount(Budget budget) {
        YearMonth budgetMonth = budget.getBudgetMonth();
        LocalDate startDate = budgetMonth.atDay(1);
        LocalDate endDate = budgetMonth.atEndOfMonth();
        
        BigDecimal spentAmount = transactionRepository.sumExpensesByCategoryAndDateRange(
                budget.getUser(), budget.getCategory().getId(), startDate, endDate);
        
        if (spentAmount == null) {
            spentAmount = BigDecimal.ZERO;
        }
        
        budget.setSpentAmount(spentAmount);
    }
    
    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
    
    private BudgetDto.BudgetResponse convertToBudgetResponse(Budget budget) {
        BudgetDto.BudgetResponse response = modelMapper.map(budget, BudgetDto.BudgetResponse.class);
        response.setCategory(modelMapper.map(budget.getCategory(), CategoryDto.CategoryResponse.class));
        response.setUsagePercentage(budget.getUsagePercentage());
        response.setIsOverBudget(budget.isOverBudget());
        response.setShouldAlert(budget.shouldAlert());
        return response;
    }
}
