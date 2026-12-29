package com.expensetracker.mapper;

import com.expensetracker.dto.ExpenseRequestDTO;
import com.expensetracker.dto.ExpenseResponseDTO;
import com.expensetracker.model.Expense;

public class ExpenseMapper
{
	//from dto -> entity
	public static Expense toEntity(ExpenseRequestDTO dtoRequest)
	{
	    Expense expense = new Expense();

	    expense.setDescription(dtoRequest.description());
	    expense.setAmount(dtoRequest.amount());
	    expense.setCategory(dtoRequest.category());
	    expense.setDate(dtoRequest.date());

	    return expense;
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