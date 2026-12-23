package com.expensetracker.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import com.expensetracker.repository.ExpenseRepository;


@Service
public class ExpenseService
{
	private final ExpenseRepository expenseRepository;

	public ExpenseService(ExpenseRepository expenseRepository)
	{
		this.expenseRepository = expenseRepository;
	}

	public ExpenseResponseDTO createExpense(ExpenseRequestDTO dtoRequest)
	{
		Expense savedExpense = expenseRepository
							   .save(ExpenseMapper.toEntity(dtoRequest));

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
	public Page<ExpenseResponseDTO> getAllExpenses(Pageable pageable)
	{
	    return expenseRepository.findAll(pageable)
	            .map(e -> ExpenseMapper.toResponseDTO(e));
	}
	public List<ExpenseResponseDTO> getExpensesByCategory(ExpenseCategory category)
	{
		List<Expense> searchedExpenses = expenseRepository.findByCategory(category);

		List<ExpenseResponseDTO> expenseResponseDTOs = searchedExpenses.stream()
		.map(e-> ExpenseMapper.toResponseDTO(e))
		.toList();

		return expenseResponseDTOs;
	}
	public ExpenseResponseDTO getExpenseById(Long id)
	{
		Expense found = expenseRepository.findById(id).orElseThrow(()-> new ExpenseNotFoundException(id));
		
		return ExpenseMapper.toResponseDTO(found);
	}
	public void deleteExpense(Long id)
	{
		if(!expenseRepository.existsById(id))
			throw new ExpenseNotFoundException(id);
		expenseRepository.deleteById(id);
	}
	@Transactional
	public ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO dtoRequest)
	{
		//get requested expense
		Expense expense = expenseRepository.findById(id)
						   .orElseThrow(()-> new ExpenseNotFoundException(id));
		//update expense data
		expense.setDescription(dtoRequest.description());
		expense.setAmount(dtoRequest.amount());
		expense.setCategory(dtoRequest.category());
		expense.setDate(dtoRequest.date());

		//save expense
		return ExpenseMapper.toResponseDTO(expenseRepository.save(expense));
	}
	public List<ExpenseResponseDTO> getExpensesByDateRange(LocalDate start, LocalDate end)
	{
		List<Expense> expenses = expenseRepository.findByDateBetween(start, end);

		return expenses.stream()
					   .map(e -> ExpenseMapper.toResponseDTO(e))
					   .toList();
	}
	public MonthlySummaryDTO getMonthlySummary(YearMonth month)
	{
		LocalDate startDate = month.atDay(1);
		LocalDate endDate = month.atEndOfMonth();
		List<Expense> monthlyExpenses = expenseRepository.findByDateBetween(startDate, endDate);

		BigDecimal total = BigDecimal.ZERO;
		for(Expense expense : monthlyExpenses)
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

		List<Expense> expenses = expenseRepository.findByAmountBetween(low, high);

		return expenses.stream()
					   .map(e -> ExpenseMapper.toResponseDTO(e))
					   .toList();
	}
	public List<CategorySummaryDTO> getCategorySummary()
	{
	    // Retrieve all expenses
	    List<Expense> expenses = expenseRepository.findAll();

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
		LocalDate startDate = month.atDay(1);
		LocalDate endDate = month.atEndOfMonth();
		List<Expense> expenses = expenseRepository.findByCategoryAndDateBetween(category, startDate, endDate);

	    return expenses.stream()
	    	   .map(e -> ExpenseMapper.toResponseDTO(e))
	    	   .toList();
	}
}
