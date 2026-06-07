package com.example.project.controller;

import com.example.project.dto.request.TariffRequest;
import com.example.project.dto.response.TariffResponse;
import com.example.project.response.ApiResponse;
import com.example.project.service.TariffService;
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

// Admin endpoints to configure tariffs.
@RestController
@RequestMapping("/api/tariffs")
@RequiredArgsConstructor
@Tag(name = "Tariff Configuration")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class TariffController {

	private final TariffService tariffService;

	@PostMapping
	@Operation(summary = "Configure a new versioned tariff (flat or tiered)")
	public ResponseEntity<ApiResponse<TariffResponse>> create(@Valid @RequestBody TariffRequest request) {
		return ResponseUtil.created(tariffService.create(request), "Tariff configured");
	}

	@GetMapping
	@Operation(summary = "List all tariffs (all versions)")
	public ResponseEntity<ApiResponse<List<TariffResponse>>> getAll() {
		return ResponseUtil.success(tariffService.findAll(), "Tariffs retrieved");
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a tariff by id")
	public ResponseEntity<ApiResponse<TariffResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(tariffService.findById(id), "Tariff retrieved");
	}

	@PatchMapping("/{id}/active")
	@Operation(summary = "Activate or deactivate a tariff")
	public ResponseEntity<ApiResponse<TariffResponse>> setActive(
			@PathVariable Long id, @RequestParam boolean active) {
		return ResponseUtil.success(tariffService.setActive(id, active), "Tariff updated");
	}
}
