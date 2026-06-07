package com.example.project.controller;

import com.example.project.dto.request.TaxRequest;
import com.example.project.dto.response.TaxResponse;
import com.example.project.response.ApiResponse;
import com.example.project.service.TaxService;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Admin endpoints to configure taxes.
@RestController
@RequestMapping("/api/taxes")
@RequiredArgsConstructor
@Tag(name = "Tax Configuration")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class TaxController {

	private final TaxService taxService;

	@PostMapping
	@Operation(summary = "Configure a tax (e.g. VAT)")
	public ResponseEntity<ApiResponse<TaxResponse>> create(@Valid @RequestBody TaxRequest request) {
		return ResponseUtil.created(taxService.create(request), "Tax configured");
	}

	@GetMapping
	@Operation(summary = "List all taxes")
	public ResponseEntity<ApiResponse<List<TaxResponse>>> getAll() {
		return ResponseUtil.success(taxService.findAll(), "Taxes retrieved");
	}

	@PatchMapping("/{id}/active")
	@Operation(summary = "Activate or deactivate a tax")
	public ResponseEntity<ApiResponse<TaxResponse>> setActive(
			@PathVariable Long id, @RequestParam boolean active) {
		return ResponseUtil.success(taxService.setActive(id, active), "Tax updated");
	}
}
