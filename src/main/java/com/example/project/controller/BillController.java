package com.example.project.controller;

import com.example.project.dto.request.BillGenerateRequest;
import com.example.project.dto.response.BillResponse;
import com.example.project.entity.enums.BillStatus;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.security.UserPrincipal;
import com.example.project.service.BillService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Endpoints to generate, approve and view bills.
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@Tag(name = "Billing")
@SecurityRequirement(name = "bearerAuth")
public class BillController {

	private final BillService billService;

	@PostMapping("/generate")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "Generate a monthly postpaid bill from a meter reading")
	public ResponseEntity<ApiResponse<BillResponse>> generate(
			@Valid @RequestBody BillGenerateRequest request,
			@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.created(billService.generate(request, principal.getEmail()), "Bill generated");
	}

	@PostMapping("/{id}/approve")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "Approve a pending bill")
	public ResponseEntity<ApiResponse<BillResponse>> approve(
			@PathVariable Long id, @AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.success(billService.approve(id, principal.getEmail()), "Bill approved");
	}

	@PostMapping("/apply-penalties")
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Apply late-payment penalties to overdue bills")
	public ResponseEntity<ApiResponse<Integer>> applyPenalties() {
		return ResponseUtil.success(billService.applyLatePenalties(), "Penalties applied");
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "Get a bill by id")
	public ResponseEntity<ApiResponse<BillResponse>> getById(@PathVariable Long id) {
		return ResponseUtil.success(billService.findById(id), "Bill retrieved");
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List all bills (paginated)")
	public ResponseEntity<ApiResponse<PagedResponse<BillResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "createdAt") String sortBy,
			@RequestParam(defaultValue = "desc") String direction) {
		return ResponseUtil.success(billService.findAll(PageUtil.of(page, size, sortBy, direction)), "Bills retrieved");
	}

	@GetMapping("/status/{status}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List bills by status")
	public ResponseEntity<ApiResponse<PagedResponse<BillResponse>>> getByStatus(
			@PathVariable BillStatus status,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				billService.findByStatus(status, PageUtil.of(page, size, "createdAt", "desc")), "Bills retrieved");
	}

	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List bills for a customer")
	public ResponseEntity<ApiResponse<PagedResponse<BillResponse>>> getByCustomer(
			@PathVariable Long customerId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				billService.findByCustomer(customerId, PageUtil.of(page, size, "createdAt", "desc")), "Bills retrieved");
	}

	@GetMapping("/my")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "List my own bills (customer)")
	public ResponseEntity<ApiResponse<PagedResponse<BillResponse>>> getMine(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				billService.findMine(principal.getEmail(), PageUtil.of(page, size, "createdAt", "desc")),
				"Bills retrieved");
	}
}
