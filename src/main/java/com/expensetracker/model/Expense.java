package com.expensetracker.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	public Expense()
	{}

	public Expense(String description, BigDecimal amount,
	        ExpenseCategory category, LocalDate date, User user)
	{
	    this.description = description;
	    this.amount = amount;
	    this.category = category;
	    this.date = date;
	    this.user = user;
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
	public User getUser()
	{
	    return user;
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

	public void setUser(User user)
	{
		this.user = user;
	}

}