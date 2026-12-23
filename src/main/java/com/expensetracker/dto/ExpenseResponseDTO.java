package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.expensetracker.model.ExpenseCategory;

import io.swagger.v3.oas.annotations.media.Schema;

public record ExpenseResponseDTO(
	@Schema(
	    description = "Unique identifier automatically generated for the expense",
	    example = "1"
	)
	Long id,

	@Schema(
	    description = "Description of the expense",
	    example = "Weekly groceries"
	)
	String description,

	@Schema(
	    description = "Total monetary amount of the expense",
	    example = "45.90"
	)
	BigDecimal amount,

	@Schema(
	    description = "Category assigned to the expense",
	    example = "FOOD"
	)
	ExpenseCategory category,

	@Schema(
	    description = "Date when the expense occurred",
	    example = "2026-12-23"
	)
	LocalDate date
)
{}