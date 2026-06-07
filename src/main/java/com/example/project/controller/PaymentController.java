package com.example.project.controller;

import com.example.project.dto.request.PaymentRequest;
import com.example.project.dto.response.PaymentResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.security.UserPrincipal;
import com.example.project.service.PaymentService;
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

// Endpoints to record and view payments.
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payments")
@SecurityRequirement(name = "bearerAuth")
public class PaymentController {

	private final PaymentService paymentService;

	@PostMapping
	@PreAuthorize("hasAnyRole('FINANCE', 'ADMIN')")
	@Operation(summary = "Record a payment against any bill (FINANCE/ADMIN) — partial or full")
	public ResponseEntity<ApiResponse<PaymentResponse>> record(
			@Valid @RequestBody PaymentRequest request,
			@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.created(paymentService.record(request, principal.getEmail()), "Payment recorded");
	}

	@PostMapping("/pay")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "Pay one of my own bills (CUSTOMER) — partial or full")
	public ResponseEntity<ApiResponse<PaymentResponse>> payOwnBill(
			@Valid @RequestBody PaymentRequest request,
			@AuthenticationPrincipal UserPrincipal principal) {
		return ResponseUtil.created(
				paymentService.recordOwnPayment(request, principal.getEmail()), "Payment recorded");
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('FINANCE', 'ADMIN')")
	@Operation(summary = "List all payments (paginated)")
	public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getAll(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				paymentService.findAll(PageUtil.of(page, size, "createdAt", "desc")), "Payments retrieved");
	}

	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('FINANCE', 'ADMIN')")
	@Operation(summary = "List payment history for a customer")
	public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getByCustomer(
			@PathVariable Long customerId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				paymentService.findByCustomer(customerId, PageUtil.of(page, size, "createdAt", "desc")),
				"Payments retrieved");
	}

	@GetMapping("/my")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "List my own payment history (customer)")
	public ResponseEntity<ApiResponse<PagedResponse<PaymentResponse>>> getMine(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				paymentService.findMine(principal.getEmail(), PageUtil.of(page, size, "createdAt", "desc")),
				"Payments retrieved");
	}
}
