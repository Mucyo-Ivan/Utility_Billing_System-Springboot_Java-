package com.example.project.service;

import com.example.project.dto.request.LoginRequest;
import com.example.project.dto.request.OtpEmailRequest;
import com.example.project.dto.request.RefreshTokenRequest;
import com.example.project.dto.request.RegisterRequest;
import com.example.project.dto.request.SetPasswordRequest;
import com.example.project.dto.request.VerifyOtpRequest;
import com.example.project.dto.response.AuthResponse;

// Authentication operations: register, verify OTP, login and token refresh.
public interface AuthService {

	void register(RegisterRequest request);

	void verifyOtp(VerifyOtpRequest request);

	/** Admin-created users verify the emailed code and set their own password here. */
	void setPassword(SetPasswordRequest request);

	void resendOtp(OtpEmailRequest request);

	AuthResponse login(LoginRequest request);

	AuthResponse refresh(RefreshTokenRequest request);
}
