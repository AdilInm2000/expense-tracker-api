package com.expensetracker.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.expensetracker.service.JwtService;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter
{
	private final RestAuthenticationEntryPoint authenticationEntryPoint;
	private final JwtService jwtService;

	public JwtAuthenticationFilter(
	        JwtService jwtService,
	        RestAuthenticationEntryPoint authenticationEntryPoint)
	{
	    this.jwtService = jwtService;
	    this.authenticationEntryPoint = authenticationEntryPoint;
	}
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");
		System.out.println("JWT FILTER HEADER: " + authHeader);

		if (authHeader == null || !authHeader.startsWith("Bearer "))
		{
		    filterChain.doFilter(request, response);
		    return;
		}

		try
		{
			String token = authHeader.substring(7);
			String email = jwtService.extractSubject(token);

			UsernamePasswordAuthenticationToken authentication =
			        new UsernamePasswordAuthenticationToken(
			                email,
			                null,
			                Collections.emptyList()
			        );

			SecurityContextHolder.getContext().setAuthentication(authentication);
		}
		catch (JwtException | IllegalArgumentException e)
		{
		    authenticationEntryPoint.commence(
		        request,
		        response,
		        new BadCredentialsException("Invalid or expired JWT", e));

		    return;
		}
		
		filterChain.doFilter(request, response);	
	}

}