package com.expensetracker.dto;

import java.math.BigDecimal;

import com.expensetracker.model.ExpenseCategory;

import io.swagger.v3.oas.annotations.media.Schema;

public record CategorySummaryDTO(
	@Schema(
	    description = "Expense category",
	    example = "FOOD"
	)
	ExpenseCategory category,

	@Schema(
	    description = "Total amount spent in this category",
	    example = "250.75"
	)
	BigDecimal totalExpenses,

	@Schema(
	    description = "Number of expenses recorded in this category",
	    example = "12"
	)
	long numberOfExpenses
	)
{}