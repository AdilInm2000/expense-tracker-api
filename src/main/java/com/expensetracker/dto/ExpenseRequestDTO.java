package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.expensetracker.model.ExpenseCategory;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ExpenseRequestDTO(
	@NotBlank
	String description,
	@Positive
	@NotNull
	@Digits(integer = 10, fraction = 2)
	BigDecimal amount,
	@NotNull
	ExpenseCategory category,
	@NotNull
	LocalDate date
)
{}