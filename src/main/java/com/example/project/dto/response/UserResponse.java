package com.example.project.dto.response;

import com.example.project.entity.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

// User details returned to clients.
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

	private Long id;
	private String fullName;
	private String email;
	private String phone;
	private Status status;
	private Set<String> roles;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
