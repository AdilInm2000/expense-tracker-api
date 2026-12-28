package com.expensetracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
	@NotBlank
	@Size(max = 100)
	String name,

	@NotBlank
	@Email
	String email,
	
	@Size(min = 8, max = 72)
	@NotBlank
	String password
){}