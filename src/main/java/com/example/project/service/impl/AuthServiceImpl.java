package com.example.project.service.impl;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.request.OtpEmailRequest;
import com.example.project.dto.request.RefreshTokenRequest;
import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.request.SetPasswordRequest;
import com.example.project.dto.request.VerifyOtpRequest;
import com.example.project.dto.response.AuthResponse;
import com.example.project.dto.response.UserResponse;
import com.example.project.entity.Role;
import com.example.project.entity.Role.RoleName;
import com.example.project.entity.User;
import com.example.project.entity.enums.Status;
import com.example.project.exception.DuplicateResourceException;
import com.example.project.exception.ForbiddenException;
import com.example.project.exception.UnauthorizedException;
import com.example.project.mapper.UserMapper;
import com.example.project.repository.RoleRepository;
import com.example.project.repository.UserRepository;
import com.example.project.security.JwtUtil;
import com.example.project.security.UserPrincipal;
import com.example.project.service.AuthService;
import com.example.project.service.OtpService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;

// Implements authentication and the OTP-gated login flow.
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtUtil jwtUtil;
	private final UserMapper userMapper;
	private final OtpService otpService;

	@Value("${app.security.max-failed-attempts:5}")
	private int maxFailedAttempts;

	@Value("${app.security.lock-duration-minutes:15}")
	private int lockDurationMinutes;

	@Override
	@Transactional
	public void register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException("Email already registered");
		}
		User user = User.builder()
				.fullName(request.getFullName())
				.email(request.getEmail())
				.phone(request.getPhone())
				.password(passwordEncoder.encode(request.getPassword()))
				.status(request.getStatus() != null ? request.getStatus() : Status.ACTIVE)
				.emailVerified(false)
				.roles(Set.of(getRole(RoleName.ROLE_CUSTOMER)))
				.build();
		userRepository.save(user);
		log.info("New customer registered (pending OTP verification): {}", user.getEmail());
		otpService.generateAndSend(user.getEmail(), user.getFullName());
	}

	@Override
	public void verifyOtp(VerifyOtpRequest request) {
		otpService.verify(request);
	}

	@Override
	@Transactional
	public void setPassword(SetPasswordRequest request) {
		// Validate the emailed code, then set the user's chosen password and activate the account.
		User user = otpService.verifyCode(request.getEmail(), request.getOtp());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setEmailVerified(true);
		userRepository.save(user);
		log.info("Password set and account activated for {}", user.getEmail());
	}

	@Override
	public void resendOtp(OtpEmailRequest request) {
		otpService.resend(request);
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		// Not @Transactional: failed-attempt/lockout writes must commit even when login throws.
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

		if (!user.isEmailVerified()) {
			throw new ForbiddenException("Account not verified. Enter the OTP sent to your email before logging in.");
		}
		if (user.getStatus() != Status.ACTIVE) {
			throw new ForbiddenException("Account is inactive. Please contact the administrator.");
		}
		if (isLocked(user)) {
			long minutes = Math.max(1, Duration.between(LocalDateTime.now(), user.getLockedUntil()).toMinutes() + 1);
			throw new ForbiddenException("Account locked due to too many failed attempts. Try again in "
					+ minutes + " minute(s).");
		}

		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
		} catch (BadCredentialsException ex) {
			registerFailedAttempt(user);
			throw new UnauthorizedException("Invalid email or password");
		}

		if (user.getFailedLoginAttempts() > 0 || user.getLockedUntil() != null) {
			user.setFailedLoginAttempts(0);
			user.setLockedUntil(null);
			userRepository.save(user);
		}
		UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
		log.info("User logged in: {}", principal.getEmail());
		return buildAuthResponse(principal);
	}

	@Override
	public AuthResponse refresh(RefreshTokenRequest request) {
		String token = request.getRefreshToken();
		if (!jwtUtil.isRefreshToken(token)) {
			throw new UnauthorizedException("Invalid refresh token");
		}
		String email = jwtUtil.extractUsername(token);
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UnauthorizedException("User not found"));
		UserPrincipal principal = new UserPrincipal(user);
		if (!jwtUtil.isTokenValid(token, principal)) {
			throw new UnauthorizedException("Refresh token expired");
		}
		return buildAuthResponse(principal);
	}

	private boolean isLocked(User user) {
		return user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now());
	}

	private void registerFailedAttempt(User user) {
		int attempts = user.getFailedLoginAttempts() + 1;
		user.setFailedLoginAttempts(attempts);
		if (attempts >= maxFailedAttempts) {
			user.setLockedUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
			user.setFailedLoginAttempts(0);
			log.warn("Account locked for {} after {} failed attempts", user.getEmail(), maxFailedAttempts);
		}
		userRepository.save(user);
	}

	private AuthResponse buildAuthResponse(UserDetails userDetails) {
		User user = userRepository.findByEmail(userDetails.getUsername())
				.orElseThrow(() -> new UnauthorizedException("User not found"));
		UserResponse userResponse = userMapper.toResponse(user);
		return AuthResponse.builder()
				.accessToken(jwtUtil.generateAccessToken(userDetails))
				.refreshToken(jwtUtil.generateRefreshToken(userDetails))
				.tokenType("Bearer")
				.user(userResponse)
				.build();
	}

	private Role getRole(RoleName name) {
		return roleRepository.findByName(name)
				.orElseThrow(() -> new IllegalStateException("Role not found: " + name));
	}
}
