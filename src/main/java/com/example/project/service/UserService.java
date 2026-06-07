package com.example.project.service;

import com.example.project.dto.request.SelfAccountUpdateRequest;
import com.example.project.dto.request.UserCreateRequest;
import com.example.project.dto.request.UserUpdateRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.response.PagedResponse;
import org.springframework.data.domain.Pageable;

// User management operations (admin) plus self-account update.
public interface UserService {

	PagedResponse<UserResponse> findAll(Pageable pageable);

	UserResponse findById(Long id);

	UserResponse getCurrentUser(String email);

	UserResponse create(UserCreateRequest request);

	UserResponse update(Long id, UserUpdateRequest request);

	/** Lets the logged-in user update their own name/phone (no privilege changes). */
	UserResponse updateOwnAccount(String email, SelfAccountUpdateRequest request);

	void delete(Long id);
}
