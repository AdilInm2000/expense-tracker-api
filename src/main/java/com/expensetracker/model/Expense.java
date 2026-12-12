package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "expenses") 
public class Expense
{
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE)
	private Long id;
	private String description;
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;
	@Enumerated(EnumType.STRING)
	private ExpenseCategory category;
	private LocalDate date;

	protected Expense()
	{}

	public Expense(String description, BigDecimal amount,
				   ExpenseCategory category, LocalDate date)
	{
		this.description = description;
		this.category = category;
		this.amount = amount;
		this.date = date;
	}

	public Long getId()
	{
		return id;
	}
	public String getDescription()
	{
		return description;
	}
	public BigDecimal getAmount()
	{
		return amount;
	}
	public ExpenseCategory getCategory()
	{
		return category;
	}
	public LocalDate getDate()
	{
		return date;
	}
	public void setDescription(String description)
	{
		this.description = description;
	}
	public void setAmount(BigDecimal amount)
	{
		this.amount = amount;
	}
	public void setCategory(ExpenseCategory category)
	{
		this.category = category;
	}
	public void setDate(LocalDate date)
	{
		this.date = date;
	}
	@Override
	public String toString() {
	    return "Expense{description='" + description + "', amount=" + amount +", "+ date +"}";
	}

}