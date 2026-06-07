package com.example.project.service.impl;

import com.example.project.dto.request.SelfAccountUpdateRequest;
import com.example.project.dto.request.UserCreateRequest;
import com.example.project.dto.request.UserUpdateRequest;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.Role;
import com.example.project.entity.Role.RoleName;
import com.example.project.entity.User;
import com.example.project.entity.enums.Status;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.mapper.UserMapper;
import com.example.project.repository.RoleRepository;
import com.example.project.repository.UserRepository;
import com.example.project.response.PagedResponse;
import com.example.project.service.OtpService;
import com.example.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

// Implements user management and role assignment rules.
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final OtpService otpService;

	@Override
	@Transactional(readOnly = true)
	public PagedResponse<UserResponse> findAll(Pageable pageable) {
		return PagedResponse.from(userRepository.findAll(pageable), userMapper::toResponse);
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		return userMapper.toResponse(getUser(id));
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return userMapper.toResponse(user);
	}

	@Override
	@Transactional
	public UserResponse create(UserCreateRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException("Email already exists");
		}
		User user = userMapper.toEntity(request);
		// The admin does not choose the password. Store an unusable random placeholder; the user
		// replaces it via /api/auth/set-password after verifying the emailed code.
		user.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));
		user.setStatus(request.getStatus() != null ? request.getStatus() : Status.ACTIVE);
		user.setEmailVerified(false); // must verify the emailed code and set a password before login
		user.setRoles(resolveRoles(request.getRoles()));
		user = userRepository.save(user);
		// Email the new user a verification code to activate the account and set their own password.
		otpService.generateAndSend(user.getEmail(), user.getFullName());
		return userMapper.toResponse(user);
	}

	@Override
	@Transactional
	public UserResponse update(Long id, UserUpdateRequest request) {
		User user = getUser(id);
		userMapper.updateEntity(user, request);
		if (request.getRoles() != null && !request.getRoles().isEmpty()) {
			user.setRoles(resolveRoles(request.getRoles()));
		}
		return userMapper.toResponse(userRepository.save(user));
	}

	@Override
	@Transactional
	public UserResponse updateOwnAccount(String email, SelfAccountUpdateRequest request) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (request.getFullName() != null) {
			user.setFullName(request.getFullName());
		}
		if (request.getPhone() != null) {
			user.setPhone(request.getPhone());
		}
		return userMapper.toResponse(userRepository.save(user));
	}

	@Override
	@Transactional
	public void delete(Long id) {
		userRepository.delete(getUser(id));
	}

	private User getUser(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
	}

	private Set<Role> resolveRoles(Set<String> roleNames) {
		if (roleNames == null || roleNames.isEmpty()) {
			return Set.of(roleRepository.findByName(RoleName.ROLE_CUSTOMER)
					.orElseThrow(() -> new IllegalStateException("ROLE_CUSTOMER not found")));
		}
		Set<Role> roles = new HashSet<>();
		for (String roleName : roleNames) {
			String normalized = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
			RoleName name;
			try {
				name = RoleName.valueOf(normalized);
			} catch (IllegalArgumentException ex) {
				throw new BadRequestException("Invalid role: " + roleName
						+ ". Allowed: ROLE_OPERATOR, ROLE_FINANCE, ROLE_CUSTOMER");
			}
			// The system has a single seeded admin; admins cannot create or promote other admins.
			if (name == RoleName.ROLE_ADMIN) {
				throw new BadRequestException("Cannot assign ROLE_ADMIN. The system has a single seeded administrator.");
			}
			roles.add(roleRepository.findByName(name)
					.orElseThrow(() -> new ResourceNotFoundException("Role not found: " + name)));
		}
		return roles;
	}
}
