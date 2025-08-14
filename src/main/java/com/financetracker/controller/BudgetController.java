package com.financetracker.controller;

import com.financetracker.dto.AuthDto;
import com.financetracker.dto.BudgetDto;
import com.financetracker.security.UserPrincipal;
import com.financetracker.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/budgets")
@Tag(name = "Budget Management", description = "Budget management and tracking APIs")
@SecurityRequirement(name = "bearerAuth")
public class BudgetController {
    
    @Autowired
    private BudgetService budgetService;
    
    @GetMapping
    @Operation(summary = "Get all user budgets")
    public ResponseEntity<AuthDto.ApiResponse> getUserBudgets(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<BudgetDto.BudgetResponse> budgets = budgetService.getUserBudgets(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budgets retrieved successfully!", budgets);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/month/{yearMonth}")
    @Operation(summary = "Get budgets for specific month")
    public ResponseEntity<AuthDto.ApiResponse> getBudgetsByMonth(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth) {
        
        List<BudgetDto.BudgetResponse> budgets = budgetService.getUserBudgetsByMonth(currentUser.getId(), yearMonth);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Monthly budgets retrieved successfully!", budgets);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{budgetId}")
    @Operation(summary = "Get budget by ID")
    public ResponseEntity<AuthDto.ApiResponse> getBudgetById(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long budgetId) {
        
        BudgetDto.BudgetResponse budget = budgetService.getBudgetById(currentUser.getId(), budgetId);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget retrieved successfully!", budget);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    @Operation(summary = "Create a new budget")
    public ResponseEntity<AuthDto.ApiResponse> createBudget(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody BudgetDto.CreateRequest createRequest) {
        
        BudgetDto.BudgetResponse budget = budgetService.createBudget(currentUser.getId(), createRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget created successfully!", budget);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{budgetId}")
    @Operation(summary = "Update a budget")
    public ResponseEntity<AuthDto.ApiResponse> updateBudget(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long budgetId,
            @Valid @RequestBody BudgetDto.UpdateRequest updateRequest) {
        
        BudgetDto.BudgetResponse budget = budgetService.updateBudget(currentUser.getId(), budgetId, updateRequest);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget updated successfully!", budget);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{budgetId}")
    @Operation(summary = "Delete a budget")
    public ResponseEntity<AuthDto.ApiResponse> deleteBudget(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long budgetId) {
        
        budgetService.deleteBudget(currentUser.getId(), budgetId);
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget deleted successfully!");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/summary")
    @Operation(summary = "Get budget summary")
    public ResponseEntity<AuthDto.ApiResponse> getBudgetSummary(@AuthenticationPrincipal UserPrincipal currentUser) {
        BudgetDto.BudgetSummary summary = budgetService.getBudgetSummary(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget summary retrieved successfully!", summary);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/alerts")
    @Operation(summary = "Get budgets requiring alerts")
    public ResponseEntity<AuthDto.ApiResponse> getBudgetsRequiringAlerts(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<BudgetDto.BudgetResponse> budgets = budgetService.getBudgetsRequiringAlerts(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget alerts retrieved successfully!", budgets);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/over-budget")
    @Operation(summary = "Get over-budget categories")
    public ResponseEntity<AuthDto.ApiResponse> getOverBudgets(@AuthenticationPrincipal UserPrincipal currentUser) {
        List<BudgetDto.BudgetResponse> budgets = budgetService.getOverBudgets(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Over-budget categories retrieved successfully!", budgets);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "Refresh all budget amounts")
    public ResponseEntity<AuthDto.ApiResponse> refreshBudgetAmounts(@AuthenticationPrincipal UserPrincipal currentUser) {
        budgetService.updateAllBudgetAmounts(currentUser.getId());
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Budget amounts refreshed successfully!");
        return ResponseEntity.ok(response);
    }
}
