package com.expensetracker.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseCategory;

public interface ExpenseRepository extends JpaRepository<Expense, Long>
{
	List<Expense> findByUserIdAndCategoryAndDateBetween(
	        Long userId,
	        ExpenseCategory category,
	        LocalDate startDate,
	        LocalDate endDate);
	List<Expense> findByUserIdAndAmountBetween(Long userId, BigDecimal low, BigDecimal high);
	List<Expense> findByUserIdAndDateBetween(
	        Long userId, LocalDate start, LocalDate end);
	List<Expense> findAllByUserId(Long userId);
	Page<Expense> findAllByUserId(Long userId, Pageable pageable);
	List<Expense> findByUserIdAndCategory(Long userId, ExpenseCategory category);
	List<Expense> findByCategory(ExpenseCategory category);
	List<Expense> findByDateBetween(LocalDate startDate, LocalDate endDate);
	List<Expense> findByAmountBetween(BigDecimal low, BigDecimal high);
	List<Expense> findByCategoryAndDateBetween(ExpenseCategory category, LocalDate startDate, LocalDate endDate);
}