package com.expensetracker.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

	@Operation(
	    summary = "Create a new expense",
	    description = "Creates an expense using the provided description, amount, category and date."
	)
	@ApiResponses(value = {
	    @ApiResponse(responseCode = "201", description = "Expense created successfully"),
	    @ApiResponse(responseCode = "400", description = "Invalid expense data")
	})
	@PostMapping
	public ResponseEntity<ExpenseResponseDTO> createExpense(@Valid @RequestBody ExpenseRequestDTO expense)
	{
		return ResponseEntity.status(HttpStatus.CREATED)
			  				 .body(expenseService.createExpense(expense));
	}

	@Operation(
	    summary = "Get all expenses",
	    description = """
	            Retrieves expenses using pagination and sorting.

	            Pagination parameters:
	            - page: Page number (starts at 0).
	            - size: Number of expenses per page.

	            Sorting examples:
	            - sort=date,desc (newest first).
	            - sort=date,asc (oldest first).
	            - sort=amount,desc (highest amount first).
	            """
	)
	@ApiResponses(
		@ApiResponse(responseCode = "200", description = "Expenses retrieved successfully")
	)
	@GetMapping
	public Page<ExpenseResponseDTO> getAllExpenses(Pageable pageable)
	{
	    return expenseService.getAllExpenses(pageable);
	}

	@Operation(
		summary = "Get expense by id"
	)
	@ApiResponses(value = {
	    @ApiResponse(responseCode = "200", description = "Expense found"),
	    @ApiResponse(responseCode = "404", description = "Expense not found")
	})
	@GetMapping("/{id}")
	public ExpenseResponseDTO getExpenseById(@PathVariable Long id)
	{
		return expenseService.getExpenseById(id);
	}

	@Operation(summary = "Delete an expense")
	@ApiResponses(value = {
	    @ApiResponse(responseCode = "204", description = "Expense deleted successfully"),
	    @ApiResponse(responseCode = "404", description = "Expense not found")
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteExpense(@PathVariable Long id)
	{
		expenseService.deleteExpense(id);
		return ResponseEntity.noContent().build();
	}

	@Operation(summary = "Update an existing expense")
	@ApiResponses(value = {
	    @ApiResponse(responseCode = "200", description = "Expense updated successfully"),
	    @ApiResponse(responseCode = "400", description = "Invalid expense data"),
	    @ApiResponse(responseCode = "404", description = "Expense not found")
	})
	@PutMapping("/{id}")
	public ExpenseResponseDTO updateExpense(@PathVariable Long id,
											@Valid @RequestBody ExpenseRequestDTO expense)
	{
		return expenseService.updateExpense(id, expense);
	}

	@Operation(summary = "Get expenses by category")
	@GetMapping("/category/{category}")
	public List<ExpenseResponseDTO> getExpensesByCategory(
		@Parameter(description = "Expense category",example = "FOOD")
		@PathVariable ExpenseCategory category)
	{
		return expenseService.getExpensesByCategory(category);
	}

	@Operation(summary = "Get expenses within a date range")
	@GetMapping("/date-range")
	public List<ExpenseResponseDTO> getExpensesByDateRange(
					@Parameter(description = "Start date (inclusive)", example = "2026-12-01")//documentation for swagger
					@RequestParam LocalDate startDate,
					@Parameter(description = "End date (inclusive)", example = "2026-12-31")
					@RequestParam LocalDate endDate)
	{
		return expenseService.getExpensesByDateRange(startDate, endDate);
	}

	@Operation(summary = "Get monthly expense summary")
	@GetMapping("/monthly-summary")
	public MonthlySummaryDTO getMonthlySummary(
		@Parameter(description = "Month to summarize, using the YYYY-MM format", example = "2026-12")//documentation for swagger
		@RequestParam YearMonth month)
	{
		return expenseService.getMonthlySummary(month);
	}

	@Operation(summary = "Get expenses within an amount range")
	@GetMapping("/amount-range")
	public List<ExpenseResponseDTO> getExpensesByAmountRange(
		@Parameter(description = "Minimum expense amount",example = "10.00")
		@RequestParam BigDecimal min,
		@Parameter(description = "Maximum expense amount",example = "500.00")
		@RequestParam BigDecimal max)
	{
		return expenseService.getExpensesByAmountRange(min, max);
	}

	@Operation(summary = "Get expense summary grouped by category")
	@GetMapping("/category-summary")
	public List<CategorySummaryDTO> getCategorySummary()
	{
		return expenseService.getCategorySummary();
	}

	@Operation(summary = "Get expenses by category and month")
	@GetMapping("/filter")
	public List<ExpenseResponseDTO> getExpensesByCategoryAndMonth(
		@Parameter(description = "Expense category",example = "FOOD")
		@RequestParam ExpenseCategory category,
		@Parameter(description = "Month to summarize, using the YYYY-MM format", example = "2026-12")//documentation for swagger
		@RequestParam YearMonth month)
	{
		return expenseService.getExpensesByCategoryAndMonth(category, month);
	}
}