package com.example.project.exception;

// Thrown when an action is not allowed; mapped to HTTP 403.
public class ForbiddenException extends RuntimeException {

	public ForbiddenException(String message) {
		super(message);
	}
}
