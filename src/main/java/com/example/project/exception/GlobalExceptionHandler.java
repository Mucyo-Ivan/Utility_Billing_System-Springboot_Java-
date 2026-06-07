package com.example.project.exception;

import com.example.project.response.ApiResponse;
import com.example.project.util.ResponseUtil;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;

/**
 * Translates exceptions into clean, consistent {@link ApiResponse} error payloads.
 * Stack traces are never returned to clients; unexpected errors are logged server-side only.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
		return ResponseUtil.error(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler({BadRequestException.class, ValidationException.class})
	public ResponseEntity<ApiResponse<Void>> handleBadRequest(RuntimeException ex) {
		return ResponseUtil.error(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateResourceException ex) {
		return ResponseUtil.error(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler({UnauthorizedException.class, BadCredentialsException.class})
	public ResponseEntity<ApiResponse<Void>> handleUnauthorized(RuntimeException ex) {
		return ResponseUtil.error(HttpStatus.UNAUTHORIZED, ex.getMessage());
	}

	@ExceptionHandler({ForbiddenException.class, AccessDeniedException.class,
			DisabledException.class, LockedException.class})
	public ResponseEntity<ApiResponse<Void>> handleForbidden(RuntimeException ex) {
		return ResponseUtil.error(HttpStatus.FORBIDDEN, ex.getMessage());
	}

	/** Body validation (@Valid on DTOs). */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
		String message = ex.getBindingResult().getFieldErrors().stream()
				.map(this::formatFieldError)
				.collect(Collectors.joining("; "));
		return ResponseUtil.error(HttpStatus.BAD_REQUEST, message);
	}

	/** Param/path-level constraint validation. */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleConstraint(ConstraintViolationException ex) {
		return ResponseUtil.error(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	/** Malformed JSON, or invalid enum/number values in the request body. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException ex) {
		return ResponseUtil.error(HttpStatus.BAD_REQUEST,
				"Malformed or invalid request body. Please check field types and allowed values.");
	}

	/** Wrong type in a path variable or query param (e.g. an invalid enum or non-numeric id). */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
		String required = ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "the expected type";
		return ResponseUtil.error(HttpStatus.BAD_REQUEST,
				"Invalid value '" + ex.getValue() + "' for '" + ex.getName() + "'. Expected " + required + ".");
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<ApiResponse<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
		return ResponseUtil.error(HttpStatus.BAD_REQUEST, "Missing required parameter: " + ex.getParameterName());
	}

	/** Database constraint violations (unique keys, not-null, etc.) surfaced cleanly. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
		log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
		return ResponseUtil.error(HttpStatus.CONFLICT,
				"The request conflicts with existing data (a unique or required field constraint was violated).");
	}

	/** Unknown route (no matching handler or static resource). */
	@ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
	public ResponseEntity<ApiResponse<Void>> handleNotFoundRoute(Exception ex) {
		return ResponseUtil.error(HttpStatus.NOT_FOUND, "The requested resource was not found.");
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
		return ResponseUtil.error(HttpStatus.METHOD_NOT_ALLOWED,
				"HTTP method " + ex.getMethod() + " is not supported for this endpoint.");
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
		return ResponseUtil.error(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
				"Content type not supported. Use application/json.");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
		log.error("Unhandled exception", ex);
		return ResponseUtil.error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
	}

	private String formatFieldError(FieldError error) {
		return error.getField() + ": " + error.getDefaultMessage();
	}
}
