package com.example.project.util;

import java.security.SecureRandom;

public final class OTPGenerator {

	private static final SecureRandom RANDOM = new SecureRandom();

	private OTPGenerator() {
	}

	/** Generates a numeric OTP of the requested length (e.g. 6 → "048213"). */
	public static String generate(int length) {
		StringBuilder sb = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			sb.append(RANDOM.nextInt(10));
		}
		return sb.toString();
	}
}
