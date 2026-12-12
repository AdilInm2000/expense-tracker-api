package com.expensetracker.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.dto.CategorySummaryDTO;
import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.dto.MonthlySummaryDTO;
import com.expensetracker.model.ExpenseCategory;
import com.expensetracker.service.ExpenseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController
{
	private final ExpenseService expenseService;

	public ExpenseController(ExpenseService expenseService)
	{
		this.expenseService = expenseService;
	}

	@PostMapping
	public ResponseEntity<ExpenseResponseDTO> createExpense(@Valid @RequestBody ExpenseRequestDTO expense)
	{
		return ResponseEntity.status(HttpStatus.CREATED)
			  				 .body(expenseService.createExpense(expense));
	}
	@GetMapping
	public List<ExpenseResponseDTO> getAllExpenses()
	{
		return expenseService.getAllExpenses();
	}

	@GetMapping("/{id}")
	public ExpenseResponseDTO getExpenseById(@PathVariable Long id)
	{
		return expenseService.getExpenseById(id);
	}
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteExpense(@PathVariable Long id)
	{
		expenseService.deleteExpense(id);
		return ResponseEntity.noContent().build();
	}
	@PutMapping("/{id}")
	public ExpenseResponseDTO updateExpense(@PathVariable Long id,
											@Valid @RequestBody ExpenseRequestDTO expense)
	{
		return expenseService.updateExpense(id, expense);
	}
	@GetMapping("/category/{category}")
	public List<ExpenseResponseDTO> getExpensesByCategory(@PathVariable ExpenseCategory category)
	{
		return expenseService.getExpensesByCategory(category);
	}
	@GetMapping("/date-range")
	public List<ExpenseResponseDTO> getExpensesByDateRange(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate)
	{
		return expenseService.getExpensesByDateRange(startDate, endDate);
	}
	@GetMapping("/monthly-summary")
	public MonthlySummaryDTO getMonthlySummary(@RequestParam YearMonth month)
	{
		return expenseService.getMonthlySummary(month);
	}
	@GetMapping("/amount-range")
	public List<ExpenseResponseDTO> getExpensesByAmountRange(@RequestParam BigDecimal min,
															 @RequestParam BigDecimal max)
	{
		return expenseService.getExpensesByAmountRange(min, max);
	}
	@GetMapping("/category-summary")
	public List<CategorySummaryDTO> getCategorySummary()
	{
		return expenseService.getCategorySummary();
	}
	@GetMapping("/filter")
	public List<ExpenseResponseDTO> getExpensesByCategoryAndMonth(@RequestParam ExpenseCategory category,
																  @RequestParam YearMonth month)
	{
		return expenseService.getExpensesByCategoryAndMonth(category, month);
	}
}