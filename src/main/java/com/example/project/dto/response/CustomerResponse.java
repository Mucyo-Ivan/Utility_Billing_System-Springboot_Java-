package com.example.project.dto.response;

import com.example.project.entity.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Customer details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerResponse {

	private Long id;
	private String fullName;
	private String nationalId;
	private String email;
	private String phone;
	private String address;
	private Status status;
	private Long userId;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
