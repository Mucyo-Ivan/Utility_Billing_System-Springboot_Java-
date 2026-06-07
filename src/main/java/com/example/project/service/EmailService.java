package com.example.project.service;

// Sends OTP and notification emails.
public interface EmailService {

	/**
	 * Sends a WASAC/REG-branded notification email. Best-effort: failures are logged, not thrown,
	 * so billing/payment transactions are never rolled back by an email problem.
	 */
	void sendNotification(String to, String subject, String customerName, String message);

	/** Sends a styled OTP verification email used to activate a newly registered account. */
	void sendOtp(String to, String name, String otp, int expiryMinutes);

	/** Sends a detailed, branded payment-receipt email (progress bar + penalty countdown). */
	void sendPaymentReceipt(String to, com.example.project.dto.PaymentReceipt receipt);
}
