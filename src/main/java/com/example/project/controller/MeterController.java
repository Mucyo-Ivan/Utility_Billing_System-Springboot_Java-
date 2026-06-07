package com.example.project.controller;

import com.example.project.dto.request.MeterRequest;
import com.example.project.dto.response.MeterResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.service.MeterService;
import com.example.project.util.PageUtil;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Meter management endpoints.
@RestController
@RequestMapping("/api/meters")
@RequiredArgsConstructor
@Tag(name = "Meter Management")
@SecurityRequirement(name = "bearerAuth")
public class MeterController {

	private final MeterService meterService;

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
	@Operation(summary = "Register a new meter for a customer")
	public ResponseEntity<ApiResponse<MeterResponse>> create(@Valid @RequestBody MeterRequest request) {
		return ResponseUtil.created(meterService.create(request), "Meter created");
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
	@Operation(summary = "Update a meter")
	public ResponseEntity<ApiResponse<MeterResponse>> update(
			@PathVariable Long id, @Valid @RequestBody MeterRequest request) {
		return ResponseUtil.success(meterService.update(id, request), "Meter updated");
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(summary = "Get a meter by id")
	public ResponseEntity<ApiResponse<MeterResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(meterService.findById(id), "Meter retrieved");
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(summary = "List meters (paginated)")
	public ResponseEntity<ApiResponse<PagedResponse<MeterResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String direction) {
		return ResponseUtil.success(meterService.findAll(PageUtil.of(page, size, sortBy, direction)), "Meters retrieved");
	}

	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR', 'FINANCE')")
	@Operation(summary = "List meters of a customer")
	public ResponseEntity<ApiResponse<PagedResponse<MeterResponse>>> getByCustomer(
			@PathVariable Long customerId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				meterService.findByCustomer(customerId, PageUtil.of(page, size, "createdAt", "desc")),
				"Meters retrieved");
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Delete a meter")
	public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
		meterService.delete(id);
		return ResponseUtil.success(null, "Meter deleted");
	}
}
