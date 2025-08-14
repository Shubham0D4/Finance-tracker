package com.financetracker.service;

import com.financetracker.dto.CategoryDto;
import com.financetracker.dto.TransactionDto;
import com.financetracker.entity.Category;
import com.financetracker.entity.Transaction;
import com.financetracker.entity.User;
import com.financetracker.exception.BadRequestException;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.repository.CategoryRepository;
import com.financetracker.repository.TransactionRepository;
import com.financetracker.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ModelMapper modelMapper;
    
    @Transactional(readOnly = true)
    public Page<TransactionDto.TransactionResponse> getUserTransactions(Long userId, int page, int size) {
        User user = getUserById(userId);
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Transaction> transactions = transactionRepository.findByUserOrderByTransactionDateDesc(user, pageable);
        return transactions.map(this::convertToTransactionResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionDto.TransactionResponse> getUserTransactionsByType(Long userId, Transaction.TransactionType type, int page, int size) {
        User user = getUserById(userId);
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Transaction> transactions = transactionRepository.findByUserAndTypeOrderByTransactionDateDesc(user, type, pageable);
        return transactions.map(this::convertToTransactionResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionDto.TransactionResponse> searchTransactions(Long userId, Transaction.TransactionType type, 
                                                                      Long categoryId, LocalDate startDate, LocalDate endDate,
                                                                      BigDecimal minAmount, BigDecimal maxAmount, 
                                                                      String keyword, int page, int size) {
        User user = getUserById(userId);
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Transaction> transactions = transactionRepository.findByUserWithFilters(
            user, type, categoryId, startDate, endDate, minAmount, maxAmount, keyword, pageable);
        
        return transactions.map(this::convertToTransactionResponse);
    }
    
    @Transactional(readOnly = true)
    public TransactionDto.TransactionResponse getTransactionById(Long userId, Long transactionId) {
        User user = getUserById(userId);
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));
        
        // Verify transaction belongs to user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Transaction does not belong to the user");
        }
        
        return convertToTransactionResponse(transaction);
    }
    
    public TransactionDto.TransactionResponse createTransaction(Long userId, TransactionDto.CreateRequest createRequest) {
        User user = getUserById(userId);
        Category category = categoryRepository.findById(createRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", createRequest.getCategoryId()));
        
        // Validate transaction type matches category type
        if (!createRequest.getType().name().equals(category.getType().name())) {
            throw new BadRequestException("Transaction type does not match category type");
        }
        
        Transaction transaction = new Transaction();
        transaction.setAmount(createRequest.getAmount());
        transaction.setDescription(createRequest.getDescription());
        transaction.setTransactionDate(createRequest.getTransactionDate());
        transaction.setType(createRequest.getType());
        transaction.setNotes(createRequest.getNotes());
        transaction.setUser(user);
        transaction.setCategory(category);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToTransactionResponse(savedTransaction);
    }
    
    public TransactionDto.TransactionResponse updateTransaction(Long userId, Long transactionId, 
                                                               TransactionDto.UpdateRequest updateRequest) {
        User user = getUserById(userId);
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));
        
        // Verify transaction belongs to user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Transaction does not belong to the user");
        }
        
        Category category = categoryRepository.findById(updateRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", updateRequest.getCategoryId()));
        
        // Validate transaction type matches category type
        if (!updateRequest.getType().name().equals(category.getType().name())) {
            throw new BadRequestException("Transaction type does not match category type");
        }
        
        transaction.setAmount(updateRequest.getAmount());
        transaction.setDescription(updateRequest.getDescription());
        transaction.setTransactionDate(updateRequest.getTransactionDate());
        transaction.setType(updateRequest.getType());
        transaction.setNotes(updateRequest.getNotes());
        transaction.setCategory(category);
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return convertToTransactionResponse(updatedTransaction);
    }
    
    public void deleteTransaction(Long userId, Long transactionId) {
        User user = getUserById(userId);
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", transactionId));
        
        // Verify transaction belongs to user
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Transaction does not belong to the user");
        }
        
        transactionRepository.delete(transaction);
    }
    
    @Transactional(readOnly = true)
    public TransactionDto.TransactionSummary getTransactionSummary(Long userId) {
        User user = getUserById(userId);
        
        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndType(user, Transaction.TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumAmountByUserAndType(user, Transaction.TransactionType.EXPENSE);
        Long totalTransactions = transactionRepository.countByUser(user);
        
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;
        
        BigDecimal netAmount = totalIncome.subtract(totalExpenses);
        
        return new TransactionDto.TransactionSummary(totalIncome, totalExpenses, netAmount, totalTransactions);
    }
    
    @Transactional(readOnly = true)
    public TransactionDto.TransactionSummary getTransactionSummaryByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        User user = getUserById(userId);
        
        BigDecimal totalIncome = transactionRepository.sumAmountByUserAndTypeAndDateBetween(
            user, Transaction.TransactionType.INCOME, startDate, endDate);
        BigDecimal totalExpenses = transactionRepository.sumAmountByUserAndTypeAndDateBetween(
            user, Transaction.TransactionType.EXPENSE, startDate, endDate);
        
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;
        
        BigDecimal netAmount = totalIncome.subtract(totalExpenses);
        
        Page<Transaction> transactions = transactionRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateDesc(
            user, startDate, endDate, PageRequest.of(0, 1));
        
        return new TransactionDto.TransactionSummary(totalIncome, totalExpenses, netAmount, transactions.getTotalElements());
    }
    
    @Transactional(readOnly = true)
    public List<TransactionDto.MonthlySummary> getMonthlySummary(Long userId) {
        User user = getUserById(userId);
        List<Object[]> results = transactionRepository.getMonthlySummaryByUser(user);
        
        return results.stream().map(result -> {
            int year = ((Number) result[0]).intValue();
            int month = ((Number) result[1]).intValue();
            BigDecimal totalIncome = (BigDecimal) result[2];
            BigDecimal totalExpenses = (BigDecimal) result[3];
            Long transactionCount = ((Number) result[4]).longValue();
            
            if (totalIncome == null) totalIncome = BigDecimal.ZERO;
            if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;
            
            String monthStr = year + "-" + String.format("%02d", month);
            BigDecimal netAmount = totalIncome.subtract(totalExpenses);
            
            return new TransactionDto.MonthlySummary(monthStr, totalIncome, totalExpenses, netAmount, transactionCount);
        }).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TransactionDto.CategorySummary> getCategorySummary(Long userId, Transaction.TransactionType type, 
                                                                  LocalDate startDate, LocalDate endDate) {
        User user = getUserById(userId);
        List<Object[]> results = transactionRepository.getCategorySummaryByUserAndTypeAndDateRange(
            user, type, startDate, endDate);
        
        // Calculate total amount for percentage calculation
        BigDecimal totalAmount = results.stream()
            .map(result -> (BigDecimal) result[4])
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return results.stream().map(result -> {
            Long categoryId = ((Number) result[0]).longValue();
            String categoryName = (String) result[1];
            String categoryIcon = (String) result[2];
            String categoryColor = (String) result[3];
            BigDecimal amount = (BigDecimal) result[4];
            Long transactionCount = ((Number) result[5]).longValue();
            
            BigDecimal percentage = BigDecimal.ZERO;
            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                percentage = amount.divide(totalAmount, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            }
            
            return new TransactionDto.CategorySummary(categoryId, categoryName, categoryIcon, 
                categoryColor, amount, transactionCount, percentage);
        }).collect(Collectors.toList());
    }
    
    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
    
    private TransactionDto.TransactionResponse convertToTransactionResponse(Transaction transaction) {
        TransactionDto.TransactionResponse response = modelMapper.map(transaction, TransactionDto.TransactionResponse.class);
        response.setCategory(modelMapper.map(transaction.getCategory(), CategoryDto.CategoryResponse.class));
        return response;
    }
}
