package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlySummaryDTO(
		YearMonth month,
		BigDecimal totalExpenses,
		long numberOfExpenses
		)
{}