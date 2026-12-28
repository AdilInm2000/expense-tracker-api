package com.expensetracker.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.expensetracker.dto.LoginRequestDTO;
import com.expensetracker.dto.RegisterRequestDTO;
import com.expensetracker.exception.EmailAlreadyExistsException;
import com.expensetracker.model.User;
import com.expensetracker.repository.UserRepository;

@Service
public class AuthService
{
	private final JwtService jwtService;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService)
	{
		this.jwtService = jwtService;
	    this.userRepository = userRepository;
	    this.passwordEncoder = passwordEncoder;
	}

	private boolean emailExists(String email)
	{
	    return userRepository.findByEmail(email).isPresent();
	}

	public void register(RegisterRequestDTO request)
	{
		if(emailExists(request.email()))
			throw new EmailAlreadyExistsException("Email already exists");

		String hashPassword = passwordEncoder.encode(request.password());
		
		User user = new User(
			request.name(),
			request.email(),
			hashPassword
			);

		userRepository.save(user);	
	}

	public String login(LoginRequestDTO request)
	{
		User user = userRepository.findByEmail(request.email())
					.orElseThrow(()-> new IllegalArgumentException("email or password wrong"));

		if(!passwordEncoder.matches(request.password(), user.getPassword()))
			throw new IllegalArgumentException("Email or password is incorrect");

		return jwtService.generateToken(user);
	}
	
}