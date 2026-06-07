package com.example.project.controller;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.request.OtpEmailRequest;
import com.example.project.dto.request.RefreshTokenRequest;
import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.request.SetPasswordRequest;
import com.example.project.dto.request.VerifyOtpRequest;
import com.example.project.dto.response.AuthResponse;
import com.example.project.response.ApiResponse;
import com.example.project.service.AuthService;
import com.example.project.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Auth endpoints: register, verify/resend OTP, login and refresh.
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

	private final AuthService authService;

	@PostMapping("/register")
	@Operation(summary = "Sign up as a new customer (an OTP is emailed for verification)")
	public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
		authService.register(request);
		return ResponseUtil.created(null,
				"Registration successful. A verification code has been emailed to you — verify it to log in.");
	}

	@PostMapping("/verify-otp")
	@Operation(summary = "Verify the OTP emailed at self-registration to activate the account")
	public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
		authService.verifyOtp(request);
		return ResponseUtil.success(null, "Account verified successfully. You can now log in.");
	}

	@PostMapping("/set-password")
	@Operation(summary = "For admin-created users: verify the emailed code and set your own password")
	public ResponseEntity<ApiResponse<Void>> setPassword(@Valid @RequestBody SetPasswordRequest request) {
		authService.setPassword(request);
		return ResponseUtil.success(null, "Password set and account activated. You can now log in.");
	}

	@PostMapping("/resend-otp")
	@Operation(summary = "Resend the verification OTP to an unverified account")
	public ResponseEntity<ApiResponse<Void>> resendOtp(@Valid @RequestBody OtpEmailRequest request) {
		authService.resendOtp(request);
		return ResponseUtil.success(null, "A new verification code has been emailed to you.");
	}

	@PostMapping("/login")
	@Operation(summary = "Log in and receive JWT access and refresh tokens")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
		return ResponseUtil.success(authService.login(request), "Login successful");
	}

	@PostMapping("/refresh")
	@Operation(summary = "Exchange a refresh token for a new access token")
	public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
		return ResponseUtil.success(authService.refresh(request), "Token refreshed");
	}
}
