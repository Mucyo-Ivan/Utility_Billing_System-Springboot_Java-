package com.example.project.controller;

import com.example.project.dto.response.NotificationResponse;
import com.example.project.response.ApiResponse;
import com.example.project.response.PagedResponse;
import com.example.project.security.UserPrincipal;
import com.example.project.service.NotificationService;
import com.example.project.util.PageUtil;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Endpoints to read customer notifications.
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

	private final NotificationService notificationService;

	@GetMapping("/my")
	@PreAuthorize("hasRole('CUSTOMER')")
	@Operation(summary = "List my notifications (customer)")
	public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getMine(
			@AuthenticationPrincipal UserPrincipal principal,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				notificationService.findMine(principal.getEmail(), PageUtil.of(page, size, "createdAt", "desc")),
				"Notifications retrieved");
	}

	@GetMapping("/customer/{customerId}")
	@PreAuthorize("hasAnyRole('ADMIN', 'FINANCE')")
	@Operation(summary = "List a customer's notifications")
	public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getByCustomer(
			@PathVariable Long customerId,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		return ResponseUtil.success(
				notificationService.findByCustomer(customerId, PageUtil.of(page, size, "createdAt", "desc")),
				"Notifications retrieved");
	}

	@PatchMapping("/{id}/read")
	@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
	@Operation(summary = "Mark a notification as read")
	public ResponseEntity<ApiResponse<NotificationResponse>> markRead(@PathVariable Long id) {
		return ResponseUtil.success(notificationService.markRead(id), "Notification marked as read");
	}
}
