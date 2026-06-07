package com.example.project.exception;

// Thrown for invalid requests; mapped to HTTP 400.
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}
}
