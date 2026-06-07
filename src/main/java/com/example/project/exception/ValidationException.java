package com.example.project.exception;

// Thrown for validation failures; mapped to HTTP 400.
public class ValidationException extends RuntimeException {

	public ValidationException(String message) {
		super(message);
	}
}
