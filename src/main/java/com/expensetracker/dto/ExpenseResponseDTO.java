package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.expensetracker.model.ExpenseCategory;

public record ExpenseResponseDTO(
	Long id,
	String description,
	BigDecimal amount,
	ExpenseCategory category,
	LocalDate date
)
{}