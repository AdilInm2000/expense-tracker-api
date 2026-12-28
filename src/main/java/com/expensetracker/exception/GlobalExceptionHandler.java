package com.expensetracker.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalExceptionHandler
{
	@ExceptionHandler(ExpenseNotFoundException.class)
	public ResponseEntity<String> handleExpenseNotFound(ExpenseNotFoundException e)
	{
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	}
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<List<String>> handleValidationErrors(MethodArgumentNotValidException e)
	{
		List<FieldError> fieldsList = e.getBindingResult().getFieldErrors();
		List<String> details = fieldsList.stream()
								  .map(error -> error.getField() + " : " +error.getDefaultMessage())
								  .toList();
		return ResponseEntity.badRequest().body(details);
	}
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e)
	{
		return ResponseEntity.badRequest().body(e.getMessage());
	}
	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<String> handleEmailExists(EmailAlreadyExistsException e)
	{
		return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
	}
}