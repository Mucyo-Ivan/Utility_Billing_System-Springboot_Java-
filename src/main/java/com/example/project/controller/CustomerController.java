package com.example.project.controller;

import com.example.project.dto.request.CustomerRequest;
import com.example.project.dto.request.ProfileUpdateRequest;
import com.example.project.dto.response.CustomerResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.security.UserPrincipal;
import com.example.project.service.CustomerService;
import com.example.project.util.PageUtil;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

// Customer management endpoints plus the customer's own profile.
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

	private final CustomerService customerService;

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
	@Operation(summary = "Register a new customer")
	public ResponseEntity<ApiResponse<CustomerResponse>> create(@Valid @RequestBody CustomerRequest request) {
		return ResponseUtil.created(customerService.create(request), "Customer created");
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
	@Operation(summary = "Update a customer")
	public ResponseEntity<ApiResponse<CustomerResponse>> update(
			@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
		return ResponseUtil.success(customerService.update(id, request), "Customer updated");
	}

	@GetMapping("/me")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "Get my own customer profile")
	public ResponseEntity<ApiResponse<CustomerResponse>> getMyProfile(
			@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.success(customerService.getMyProfile(principal.getEmail()), "Profile retrieved");
	}

	@PutMapping("/me")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "Update my own customer profile (name / phone / address)")
	public ResponseEntity<ApiResponse<CustomerResponse>> updateMyProfile(
			@AuthenticationPrincipal UserPrincipal principal,
			@Valid @RequestBody ProfileUpdateRequest request) {
		return ResponseUtil.success(customerService.updateMyProfile(principal.getEmail(), request), "Profile updated");
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(summary = "Get a customer by id")
	public ResponseEntity<ApiResponse<CustomerResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(customerService.findById(id), "Customer retrieved");
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(summary = "List customers (paginated, optional search by name/national id)")
	public ResponseEntity<ApiResponse<PagedResponse<CustomerResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String direction,
			@RequestParam(required = false) String search) {
		return ResponseUtil.success(
				customerService.findAll(PageUtil.of(page, size, sortBy, direction), search), "Customers retrieved");
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Delete a customer")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		customerService.delete(id);
		return ResponseUtil.success(null, "Customer deleted");
	}
}
