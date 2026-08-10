package com.azevedo.safevault.common.exception;

import com.azevedo.safevault.auth.exception.InvalidCredentialsException;
import com.azevedo.safevault.user.exception.EmailAlreadyExistsException;
import com.azevedo.safevault.user.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ProblemDetail> handleEmailAlreadyExists(
			EmailAlreadyExistsException exception,
			HttpServletRequest request
	) {

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				exception.getMessage()
		);

		problem.setTitle("Email already registered");
		problem.setProperty("timestamp", Instant.now());
		problem.setProperty("path", request.getRequestURI());

		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(problem);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> handleValidation(
			MethodArgumentNotValidException exception,
			HttpServletRequest request
	) {

		Map<String, String> errors = new LinkedHashMap<>();

		exception.getBindingResult()
				.getFieldErrors()
				.forEach(error ->
						errors.putIfAbsent(
								error.getField(),
								error.getDefaultMessage()
						)
				);

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				"Request validation failed"
		);

		problem.setTitle("Validation failed");
		problem.setProperty("timestamp", Instant.now());
		problem.setProperty("path", request.getRequestURI());
		problem.setProperty("errors", errors);

		return ResponseEntity
				.badRequest()
				.body(problem);
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ProblemDetail> handleInvalidCredentials(
			InvalidCredentialsException exception,
			HttpServletRequest request
	) {

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.UNAUTHORIZED,
				exception.getMessage()
		);

		problem.setTitle("Authentication failed");
		problem.setProperty("timestamp", Instant.now());
		problem.setProperty(
				"path",
				request.getRequestURI()
		);

		return ResponseEntity
				.status(HttpStatus.UNAUTHORIZED)
				.body(problem);
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ProblemDetail> handleUserNotFound(
			UserNotFoundException exception,
			HttpServletRequest request
	) {

		ProblemDetail problem = ProblemDetail.forStatusAndDetail(
				HttpStatus.NOT_FOUND,
				exception.getMessage()
		);

		problem.setTitle("User not found");
		problem.setProperty("timestamp", Instant.now());
		problem.setProperty("path", request.getRequestURI());

		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(problem);
	}
}