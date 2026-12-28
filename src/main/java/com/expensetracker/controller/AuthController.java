package com.expensetracker.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.expensetracker.dto.LoginRequestDTO;
import com.expensetracker.dto.RegisterRequestDTO;
import com.expensetracker.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{
	private final AuthService authService;

	public AuthController(AuthService authService)
	{
		this.authService = authService;
	}

	@PostMapping("/register")
	public String register(@Valid @RequestBody RegisterRequestDTO request)
	{
		authService.register(request);
		return "Done";
	}

	@PostMapping("/login")
	public String login(@Valid @RequestBody LoginRequestDTO request)
	{
		return authService.login(request);
	}
}
