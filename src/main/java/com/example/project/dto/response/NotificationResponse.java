package com.example.project.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Notification details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

	private Long id;
	private Long customerId;
	private String message;
	private String notificationType;
	private boolean readFlag;
	private Long billId;
	private LocalDateTime createdAt;
}
