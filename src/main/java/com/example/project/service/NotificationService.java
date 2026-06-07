package com.example.project.service;

import com.example.project.dto.response.NotificationResponse;
import com.example.project.entity.Notification;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.NotificationRepository;
import com.example.project.response.PagedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Reads the notifications raised for customers.
@Service
@RequiredArgsConstructor
public class NotificationService {

	private final NotificationRepository notificationRepository;

	@Transactional(readOnly = true)
	public PagedResponse<NotificationResponse> findByCustomer(Long customerId, Pageable pageable) {
		return PagedResponse.from(
				notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable), this::toResponse);
	}

	@Transactional(readOnly = true)
	public PagedResponse<NotificationResponse> findMine(String email, Pageable pageable) {
		return PagedResponse.from(
				notificationRepository.findByCustomerUserEmailOrderByCreatedAtDesc(email, pageable), this::toResponse);
	}

	@Transactional
	public NotificationResponse markRead(Long id) {
		Notification n = notificationRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
		n.setReadFlag(true);
		return toResponse(notificationRepository.save(n));
	}

	private NotificationResponse toResponse(Notification n) {
		return NotificationResponse.builder()
				.id(n.getId())
				.customerId(n.getCustomer().getId())
				.message(n.getMessage())
				.notificationType(n.getNotificationType())
				.readFlag(n.isReadFlag())
				.billId(n.getBill() != null ? n.getBill().getId() : null)
				.createdAt(n.getCreatedAt())
				.build();
	}
}
