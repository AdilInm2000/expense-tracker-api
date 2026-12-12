package com.expensetracker.dto;

import java.math.BigDecimal;

import com.expensetracker.model.ExpenseCategory;

public record CategorySummaryDTO(
	ExpenseCategory category,
	BigDecimal totalExpenses,
	long numberOfExpenses
	)
{}