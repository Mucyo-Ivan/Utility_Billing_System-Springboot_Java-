package com.example.project.mapper;

import com.example.project.dto.request.UserCreateRequest;
import com.example.project.dto.request.UserUpdateRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.User;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

// Converts between User entities and user request/response DTOs.
@Component
public class UserMapper {

	public User toEntity(UserCreateRequest request) {
		return User.builder()
				.fullName(request.getFullName())
				.email(request.getEmail())
				.phone(request.getPhone())
				.build();
	}

	public void updateEntity(User user, UserUpdateRequest request) {
		if (request.getFullName() != null) {
			user.setFullName(request.getFullName());
		}
		if (request.getPhone() != null) {
			user.setPhone(request.getPhone());
		}
		if (request.getStatus() != null) {
			user.setStatus(request.getStatus());
		}
	}

	public UserResponse toResponse(User user) {
		Set<String> roles = user.getRoles().stream()
				.map(role -> role.getName().name())
				.collect(Collectors.toSet());
		return UserResponse.builder()
				.id(user.getId())
				.fullName(user.getFullName())
				.email(user.getEmail())
				.phone(user.getPhone())
				.status(user.getStatus())
				.roles(roles)
				.createdAt(user.getCreatedAt())
				.updatedAt(user.getUpdatedAt())
				.build();
	}
}
