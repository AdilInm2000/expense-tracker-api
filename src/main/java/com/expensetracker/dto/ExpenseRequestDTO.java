package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.expensetracker.model.ExpenseCategory;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ExpenseRequestDTO(
	@Schema(
		description = "Description of the expense",
		example = "Weekly groceries"
	)
	@NotBlank
	String description,

	@Schema(
	    description = "Expense amount. Must be positive and have at most 2 decimal places.",
	    example = "45.90"
	)
	@Positive
	@NotNull
	@Digits(integer = 10, fraction = 2)
	BigDecimal amount,

	@Schema(
	    description = "Category of the expense",
	    example = "FOOD"
	)
	@NotNull
	ExpenseCategory category,

	@Schema(
	    description = "Date when the expense occurred",
	    example = "2026-12-23"
	)
	@NotNull
	LocalDate date
)
{}