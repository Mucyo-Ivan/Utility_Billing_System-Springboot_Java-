package com.example.project.exception;

// Thrown for failed authentication; mapped to HTTP 401.
public class UnauthorizedException extends RuntimeException {

	public UnauthorizedException(String message) {
		super(message);
	}
}
