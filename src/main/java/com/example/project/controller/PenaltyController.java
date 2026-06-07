package com.example.project.controller;

import com.example.project.dto.request.PenaltyRequest;
import com.example.project.dto.response.PenaltyResponse;
import com.example.project.response.ApiResponse;
import com.example.project.service.PenaltyService;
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

// Admin endpoints to configure penalties.
@RestController
@RequestMapping("/api/penalties")
@RequiredArgsConstructor
@Tag(name = "Penalty Configuration")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class PenaltyController {

	private final PenaltyService penaltyService;

	@PostMapping
	@Operation(summary = "Configure a late-payment penalty")
	public ResponseEntity<ApiResponse<PenaltyResponse>> create(@Valid @RequestBody PenaltyRequest request) {
		return ResponseUtil.created(penaltyService.create(request), "Penalty configured");
	}

	@GetMapping
	@Operation(summary = "List all penalties")
	public ResponseEntity<ApiResponse<List<PenaltyResponse>>> getAll() {
		return ResponseUtil.success(penaltyService.findAll(), "Penalties retrieved");
	}

	@PatchMapping("/{id}/active")
	@Operation(summary = "Activate or deactivate a penalty")
	public ResponseEntity<ApiResponse<PenaltyResponse>> setActive(
			@PathVariable Long id, @RequestParam boolean active) {
		return ResponseUtil.success(penaltyService.setActive(id, active), "Penalty updated");
	}
}
