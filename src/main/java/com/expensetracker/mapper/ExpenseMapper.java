package com.expensetracker.mapper;

import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.model.Expense;

public class ExpenseMapper
{
	//from dto -> entity
	public static Expense toEntity(ExpenseRequestDTO dtoRequest)
	{

		return new Expense(
						   dtoRequest.description(),
						   dtoRequest.amount(),
						   dtoRequest.category(),
						   dtoRequest.date()
						   );
	}
	//from entity -> responseDto
	public static ExpenseResponseDTO toResponseDTO(Expense expense)
	{
		return new ExpenseResponseDTO(
						   expense.getId(),
						   expense.getDescription(),
						   expense.getAmount(),
						   expense.getCategory(),
						   expense.getDate()
						   );
	}
}