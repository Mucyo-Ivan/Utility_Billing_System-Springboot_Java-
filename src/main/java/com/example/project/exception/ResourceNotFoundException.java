package com.example.project.exception;

// Thrown when a resource cannot be found; mapped to HTTP 404.
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
