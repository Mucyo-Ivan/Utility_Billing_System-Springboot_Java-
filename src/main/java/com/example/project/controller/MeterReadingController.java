package com.example.project.controller;

import com.example.project.dto.request.MeterReadingRequest;
import com.example.project.dto.response.MeterReadingResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.service.MeterReadingService;
import com.example.project.util.PageUtil;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Endpoints for operators to capture and view meter readings.
@RestController
@RequestMapping("/api/readings")
@RequiredArgsConstructor
@Tag(name = "Meter Readings")
@SecurityRequirement(name = "bearerAuth")
public class MeterReadingController {

	private final MeterReadingService readingService;

	@PostMapping
	@PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN')")
	@Operation(summary = "Capture a meter reading (operator)")
	public ResponseEntity<ApiResponse<MeterReadingResponse>> capture(@Valid @RequestBody MeterReadingRequest request) {
		return ResponseUtil.created(readingService.capture(request), "Reading captured");
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN', 'FINANCE')")
	@Operation(summary = "Get a reading by id")
	public ResponseEntity<ApiResponse<MeterReadingResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(readingService.findById(id), "Reading retrieved");
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN', 'FINANCE')")
	@Operation(summary = "List readings (paginated)")
	public ResponseEntity<ApiResponse<PagedResponse<MeterReadingResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String direction) {
		return ResponseUtil.success(
				readingService.findAll(PageUtil.of(page, size, sortBy, direction)), "Readings retrieved");
	}

	@GetMapping("/meter/{meterId}")
	@PreAuthorize("hasAnyRole('OPERATOR', 'ADMIN', 'FINANCE')")
	@Operation(summary = "List readings for a meter")
	public ResponseEntity<ApiResponse<PagedResponse<MeterReadingResponse>>> getByMeter(
			@PathVariable Long meterId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				readingService.findByMeter(meterId, PageUtil.of(page, size, "billingYear", "desc")),
				"Readings retrieved");
	}
}
