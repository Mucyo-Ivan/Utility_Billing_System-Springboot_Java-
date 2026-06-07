package com.example.project.service;

import com.example.project.dto.request.OtpEmailRequest;
import com.example.project.dto.request.VerifyOtpRequest;
import com.example.project.entity.OtpVerification;
import com.example.project.entity.User;
import com.example.project.exception.BadRequestException;
import com.example.project.exception.ResourceNotFoundException;
import com.example.project.repository.OtpVerificationRepository;
import com.example.project.repository.UserRepository;
import com.example.project.util.OTPGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Issues and verifies one-time passwords that activate newly registered accounts. */
@Service
@RequiredArgsConstructor
public class OtpService {

	private final OtpVerificationRepository otpRepository;
	private final UserRepository userRepository;
	private final EmailService emailService;

	@Value("${app.otp.expiration-minutes:10}")
	private int expirationMinutes;

	@Value("${app.otp.length:6}")
	private int otpLength;

	/** Generates an OTP for the user, stores it, and emails it. */
	@Transactional
	public void generateAndSend(String email, String name) {
		String otp = OTPGenerator.generate(otpLength);
		otpRepository.save(OtpVerification.builder()
				.email(email)
				.otp(otp)
				.expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
				.verified(false)
				.build());
		emailService.sendOtp(email, name, otp, expirationMinutes);
	}

	/**
	 * Validates the latest OTP for an email (checking expiry and match), marks it used, and
	 * returns the owning user. Shared by both the verify and set-password flows.
	 */
	@Transactional
	public User verifyCode(String email, String otp) {
		OtpVerification record = otpRepository
				.findTopByEmailAndVerifiedFalseOrderByCreatedAtDesc(email)
				.orElseThrow(() -> new BadRequestException("No active verification code found. Please request a new one."));

		if (LocalDateTime.now().isAfter(record.getExpiresAt())) {
			throw new BadRequestException("Verification code has expired. Please request a new one.");
		}
		if (!record.getOtp().equals(otp)) {
			throw new BadRequestException("Invalid verification code");
		}
		record.setVerified(true);
		otpRepository.save(record);

		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	/** Verifies the OTP and marks the account as email-verified (for users who already have a password). */
	@Transactional
	public void verify(VerifyOtpRequest request) {
		User user = verifyCode(request.getEmail(), request.getOtp());
		user.setEmailVerified(true);
		userRepository.save(user);
	}

	/** Resends a fresh OTP to a not-yet-verified account. */
	@Transactional
	public void resend(OtpEmailRequest request) {
		User user = userRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new ResourceNotFoundException("No account found with this email"));
		if (user.isEmailVerified()) {
			throw new BadRequestException("This account is already verified. You can log in.");
		}
		generateAndSend(user.getEmail(), user.getFullName());
	}
}
