package com.financetracker.controller;

import com.financetracker.dto.AuthDto;
import com.financetracker.dto.TransactionDto;
import com.financetracker.entity.Transaction;
import com.financetracker.security.UserPrincipal;
import com.financetracker.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transaction Management", description = "Transaction CRUD and analytics APIs")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    @GetMapping
    @Operation(summary = "Get user transactions with pagination")
    public ResponseEntity<AuthDto.ApiResponse> getUserTransactions(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<TransactionDto.TransactionResponse> transactions = 
            transactionService.getUserTransactions(currentUser.getId(), page, size);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transactions retrieved successfully!", transactions);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search transactions with filters")
    public ResponseEntity<AuthDto.ApiResponse> searchTransactions(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(required = false) Transaction.TransactionType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<TransactionDto.TransactionResponse> transactions = transactionService.searchTransactions(
            currentUser.getId(), type, categoryId, startDate, endDate, 
            minAmount, maxAmount, keyword, page, size);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Search results retrieved successfully!", transactions);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type/{type}")
    @Operation(summary = "Get transactions by type (INCOME/EXPENSE)")
    public ResponseEntity<AuthDto.ApiResponse> getTransactionsByType(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Transaction.TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<TransactionDto.TransactionResponse> transactions = 
            transactionService.getUserTransactionsByType(currentUser.getId(), type, page, size);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transactions retrieved successfully!", transactions);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{transactionId}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<AuthDto.ApiResponse> getTransactionById(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long transactionId) {
        
        TransactionDto.TransactionResponse transaction = 
            transactionService.getTransactionById(currentUser.getId(), transactionId);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transaction retrieved successfully!", transaction);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    @Operation(summary = "Create a new transaction")
    public ResponseEntity<AuthDto.ApiResponse> createTransaction(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @Valid @RequestBody TransactionDto.CreateRequest createRequest) {
        
        TransactionDto.TransactionResponse transaction = 
            transactionService.createTransaction(currentUser.getId(), createRequest);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transaction created successfully!", transaction);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{transactionId}")
    @Operation(summary = "Update a transaction")
    public ResponseEntity<AuthDto.ApiResponse> updateTransaction(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long transactionId,
            @Valid @RequestBody TransactionDto.UpdateRequest updateRequest) {
        
        TransactionDto.TransactionResponse transaction = 
            transactionService.updateTransaction(currentUser.getId(), transactionId, updateRequest);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transaction updated successfully!", transaction);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{transactionId}")
    @Operation(summary = "Delete a transaction")
    public ResponseEntity<AuthDto.ApiResponse> deleteTransaction(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long transactionId) {
        
        transactionService.deleteTransaction(currentUser.getId(), transactionId);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transaction deleted successfully!");
        return ResponseEntity.ok(response);
    }
    
    // Analytics Endpoints
    
    @GetMapping("/summary")
    @Operation(summary = "Get overall transaction summary")
    public ResponseEntity<AuthDto.ApiResponse> getTransactionSummary(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        TransactionDto.TransactionSummary summary = 
            transactionService.getTransactionSummary(currentUser.getId());
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Transaction summary retrieved successfully!", summary);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/summary/date-range")
    @Operation(summary = "Get transaction summary for date range")
    public ResponseEntity<AuthDto.ApiResponse> getTransactionSummaryByDateRange(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        TransactionDto.TransactionSummary summary = 
            transactionService.getTransactionSummaryByDateRange(currentUser.getId(), startDate, endDate);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Date range summary retrieved successfully!", summary);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/analytics/monthly")
    @Operation(summary = "Get monthly transaction analytics")
    public ResponseEntity<AuthDto.ApiResponse> getMonthlySummary(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        
        List<TransactionDto.MonthlySummary> monthlySummary = 
            transactionService.getMonthlySummary(currentUser.getId());
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Monthly analytics retrieved successfully!", monthlySummary);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/analytics/categories")
    @Operation(summary = "Get category-wise spending analysis")
    public ResponseEntity<AuthDto.ApiResponse> getCategorySummary(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam Transaction.TransactionType type,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<TransactionDto.CategorySummary> categorySummary = 
            transactionService.getCategorySummary(currentUser.getId(), type, startDate, endDate);
        
        AuthDto.ApiResponse response = new AuthDto.ApiResponse(true, "Category analysis retrieved successfully!", categorySummary);
        return ResponseEntity.ok(response);
    }
}
