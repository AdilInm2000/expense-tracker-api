package com.expensetracker.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlySummaryDTO(
		@Schema(
		    description = "Month covered by the expense summary",
		    example = "2026-12"
		)
		YearMonth month,

		@Schema(
		    description = "Total amount spent during the specified month",
		    example = "1250.75"
		)
		BigDecimal totalExpenses,

		@Schema(
		    description = "Total number of expenses recorded during the specified month",
		    example = "35"
		)
		long numberOfExpenses
		)
{}