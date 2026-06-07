package com.example.project.controller;

import com.example.project.dto.request.SelfAccountUpdateRequest;
import com.example.project.dto.request.UserCreateRequest;
import com.example.project.dto.request.UserUpdateRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.security.UserPrincipal;
import com.example.project.service.UserService;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Admin user-management endpoints plus the caller's own account.
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

	private final UserService userService;

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "List all users (paginated)")
	public ResponseEntity<ApiResponse<PagedResponse<UserResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String direction) {
		Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
		Pageable pageable = PageRequest.of(page, size, sort);
		return ResponseUtil.success(userService.findAll(pageable), "Users retrieved");
	}

	@GetMapping("/me")
	@Operation(summary = "Get my own login account")
	public ResponseEntity<ApiResponse<UserResponse>> getMe(@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.success(userService.getCurrentUser(principal.getEmail()), "Current user retrieved");
	}

	@PutMapping("/me")
	@Operation(summary = "Update my own account (name / phone)")
	public ResponseEntity<ApiResponse<UserResponse>> updateMe(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody SelfAccountUpdateRequest request) {
		return ResponseUtil.success(userService.updateOwnAccount(principal.getEmail(), request), "Account updated");
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Get a user by id")
	public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(userService.findById(id), "User retrieved");
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Register a user (OPERATOR / FINANCE / CUSTOMER). They get an emailed code to set their password.")
	public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody UserCreateRequest request) {
		return ResponseUtil.created(userService.create(request),
				"User registered. A verification code has been emailed to them to set their password and activate the account.");
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Update a user")
	public ResponseEntity<ApiResponse<UserResponse>> update(
			@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
		return ResponseUtil.success(userService.update(id, request), "User updated");
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Delete a user")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		userService.delete(id);
		return ResponseUtil.success(null, "User deleted");
	}
}
