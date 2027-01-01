package com.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.expensetracker.dto.CategorySummaryDTO;
import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.dto.MonthlySummaryDTO;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.mapper.ExpenseMapper;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseCategory;
import com.expensetracker.model.User;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.UserRepository;


@Service
public class ExpenseService
{
	private final ExpenseRepository expenseRepository;
	private final UserRepository userRepository;

	public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository)
	{
		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
	}

	public ExpenseResponseDTO createExpense(ExpenseRequestDTO dtoRequest)
	{
	    // Get the currently authenticated user.
	    User user = getCurrentUser();

	    // Convert the request DTO into an Expense entity.
	    Expense expense = ExpenseMapper.toEntity(dtoRequest);

	    // Assign the authenticated user as the expense owner.
	    expense.setUser(user);

	    // Save the expense in PostgreSQL.
	    Expense savedExpense = expenseRepository.save(expense);

	    // Convert the saved entity into a response DTO.
	    return ExpenseMapper.toResponseDTO(savedExpense);
	}
	/*public List<ExpenseResponseDTO> getAllExpenses()
	{
		List<Expense> allExpenses = expenseRepository.findAll();

		List<ExpenseResponseDTO> expenseResponseDTOs = allExpenses.stream()
		.map(e-> ExpenseMapper.toResponseDTO(e))
		.toList();

		return expenseResponseDTOs;
	}*/
	/*public Page<ExpenseResponseDTO> getAllExpenses(Pageable pageable)
	{
	    return expenseRepository.findAll(pageable)
	            .map(e -> ExpenseMapper.toResponseDTO(e));
	}*/
	public Page<ExpenseResponseDTO> getAllExpenses(Pageable pageable)
	{
	    User user = getCurrentUser();

	    return expenseRepository.findAllByUserId(user.getId(), pageable)
	            .map(e -> ExpenseMapper.toResponseDTO(e));
	}
	public List<ExpenseResponseDTO> getExpensesByCategory(ExpenseCategory category)
	{
	    // Get the authenticated user
	    User user = getCurrentUser();

	    // Retrieve only this user's expenses in the requested category
	    List<Expense> searchedExpenses =
	            expenseRepository.findByUserIdAndCategory(user.getId(), category);

	    // Convert entities into DTOs
	    List<ExpenseResponseDTO> expenseResponseDTOs = searchedExpenses.stream()
	            .map(e -> ExpenseMapper.toResponseDTO(e))
	            .toList();

	    return expenseResponseDTOs;
	}
	public ExpenseResponseDTO getExpenseById(Long id)
	{
	    // Get the currently authenticated user.
	    User user = getCurrentUser();

	    // Find the expense by ID.
	    Expense found = expenseRepository.findById(id)
	            .orElseThrow(() -> new ExpenseNotFoundException(id));

	    // Verify that the expense belongs to the authenticated user.
	    if (!found.getUser().getId().equals(user.getId()))
	    {
	        throw new ExpenseNotFoundException(id);
	    }

	    return ExpenseMapper.toResponseDTO(found);
	}
	public void deleteExpense(Long id)
	{
	    User user = getCurrentUser();

	    Expense expense = expenseRepository.findById(id)
	            .orElseThrow(() -> new ExpenseNotFoundException(id));

	    if (!expense.getUser().getId().equals(user.getId()))
	    {
	        throw new ExpenseNotFoundException(id);
	    }

	    expenseRepository.delete(expense);
	}
	@Transactional
	public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO dtoRequest)
	{
	    // Get the authenticated user
	    User user = getCurrentUser();

	    // Get the requested expense
	    Expense expense = expenseRepository.findById(id)
	            .orElseThrow(() -> new ExpenseNotFoundException(id));

	    // Verify that the expense belongs to the authenticated user
	    if (!expense.getUser().getId().equals(user.getId()))
	    {
	        throw new ExpenseNotFoundException(id);
	    }

	    // Update expense data
	    expense.setDescription(dtoRequest.description());
	    expense.setAmount(dtoRequest.amount());
	    expense.setCategory(dtoRequest.category());
	    expense.setDate(dtoRequest.date());

	    // Save expense
	    return ExpenseMapper.toResponseDTO(expenseRepository.save(expense));
	}
	public List<ExpenseResponseDTO> getExpensesByDateRange(LocalDate start, LocalDate end)
	{
	    // Get the authenticated user
	    User user = getCurrentUser();

	    // Retrieve only this user's expenses within the requested date range
	    List<Expense> expenses = expenseRepository.findByUserIdAndDateBetween(
	            user.getId(), start, end);

	    // Convert entities into DTOs
	    return expenses.stream()
	            .map(e -> ExpenseMapper.toResponseDTO(e))
	            .toList();
	}
	public MonthlySummaryDTO getMonthlySummary(YearMonth month)
	{
	    User user = getCurrentUser();

	    LocalDate startDate = month.atDay(1);
	    LocalDate endDate = month.atEndOfMonth();

	    List<Expense> monthlyExpenses =
	            expenseRepository.findByUserIdAndDateBetween(
	                    user.getId(), startDate, endDate);

	    BigDecimal total = BigDecimal.ZERO;

	    for (Expense expense : monthlyExpenses)
	    {
	        total = total.add(expense.getAmount());
	    }

	    long numberOfExpenses = monthlyExpenses.size();

	    return new MonthlySummaryDTO(month, total, numberOfExpenses);
	}
	public List<ExpenseResponseDTO> getExpensesByAmountRange(BigDecimal low, BigDecimal high)
	{
		if(low.compareTo(high) > 0)
			throw new IllegalArgumentException("Minimum amount cannot be greater than maximum amount");
	    
	    User user = getCurrentUser();

		List<Expense> expenses = expenseRepository.findByUserIdAndAmountBetween(
								 user.getId(), low, high);

		return expenses.stream()
					   .map(e -> ExpenseMapper.toResponseDTO(e))
					   .toList();
	}
	public List<CategorySummaryDTO> getCategorySummary()
	{
		User user = getCurrentUser();
	    // Retrieve all expenses
	    List<Expense> expenses = expenseRepository.findAllByUserId(user.getId());

	    // Group expenses by category
	    Map<ExpenseCategory, List<Expense>> expensesByCategory = expenses.stream()
	        .collect(Collectors.groupingBy(expense -> expense.getCategory()));

	    // Calculate statistics for every category
	    List<CategorySummaryDTO> summaries = expensesByCategory.entrySet().stream()
	        .map(entry -> {

	            // Get expenses belonging to the current category
	            List<Expense> categoryExpenses = entry.getValue();

	            // Calculate the total amount
	            BigDecimal totalExpenses = categoryExpenses.stream()
	                .map(expense -> expense.getAmount())
	                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

	            // Count expenses
	            long numberOfExpenses = categoryExpenses.size();

	            // Create the summary for this category
	            return new CategorySummaryDTO(
	                entry.getKey(),
	                totalExpenses,
	                numberOfExpenses
	            );
	        })
	        .toList();

	    return summaries;
	}
	
	public List<ExpenseResponseDTO> getExpensesByCategoryAndMonth(
	        ExpenseCategory category, YearMonth month)
	{
	    User user = getCurrentUser();

	    LocalDate startDate = month.atDay(1);
	    LocalDate endDate = month.atEndOfMonth();

	    List<Expense> expenses =
	            expenseRepository.findByUserIdAndCategoryAndDateBetween(
	                    user.getId(), category, startDate, endDate);

	    return expenses.stream()
	            .map(e -> ExpenseMapper.toResponseDTO(e))
	            .toList();
	}

	private User getCurrentUser()
	{
	    // Get the authenticated user's email from Spring Security.
	    String email = SecurityContextHolder.getContext()
	            .getAuthentication()
	            .getName();

	    // Find the corresponding user in the database.
	    return userRepository.findByEmail(email)
	            .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
	}
}
